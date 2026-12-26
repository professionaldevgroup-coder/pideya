package com.juanfedevmaster.app.pideya.direcciones.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.domain.DistanciaRuta;
import com.juanfedevmaster.app.pideya.direcciones.domain.DistanciaRutaId;
import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.direcciones.dto.CoberturaResponse;
import com.juanfedevmaster.app.pideya.direcciones.repository.DistanciaRutaRepository;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteActivoDto;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import com.juanfedevmaster.app.pideya.tarifas.dto.TarifasDto;
import com.juanfedevmaster.app.pideya.tarifas.service.ConfiguracionTarifasService;
import com.juanfedevmaster.app.pideya.tarifas.service.TarifaService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/** Sin transacción propia, para no retener una conexión a la base mientras responde el servicio de mapas. */
@Service
public class CoberturaService {

	/**
	 * openrouteservice mide desde la vía más cercana, hasta a 350 m de cada punto. Por eso la ruta puede ser
	 * más corta que la línea recta, y solo se descarta sin consultar cuando se supera este margen.
	 */
	private static final double MARGEN_LINEA_RECTA_METROS = 2 * 350;

	private final DireccionService direccionService;

	private final RestauranteService restauranteService;

	private final ConfiguracionTarifasService configuracionTarifasService;

	private final TarifaService tarifaService;

	private final MapasService mapasService;

	private final DistanciaRutaRepository distanciaRutaRepository;

	public CoberturaService(DireccionService direccionService, RestauranteService restauranteService,
			ConfiguracionTarifasService configuracionTarifasService, TarifaService tarifaService,
			MapasService mapasService, DistanciaRutaRepository distanciaRutaRepository) {
		this.direccionService = direccionService;
		this.restauranteService = restauranteService;
		this.configuracionTarifasService = configuracionTarifasService;
		this.tarifaService = tarifaService;
		this.mapasService = mapasService;
		this.distanciaRutaRepository = distanciaRutaRepository;
	}

	public List<CoberturaResponse> consultarActivos(Long usuarioId, Long direccionId) {
		return calcular(direccionService.buscarPropia(usuarioId, direccionId), restauranteService.listarActivos());
	}

	/** Un resultado por restaurante, en el mismo orden. Hace como máximo una petición al servicio de mapas. */
	public List<CoberturaResponse> calcular(Direccion direccion, List<RestauranteActivoDto> restaurantes) {
		TarifasDto tarifas = configuracionTarifasService.consultar();
		List<RestauranteActivoDto> cercanos = restaurantes.stream()
				.filter(restaurante -> puedeTenerCobertura(direccion, restaurante, tarifas))
				.toList();
		Map<Long, DistanciaRuta> distancias = distancias(direccion, cercanos);
		return restaurantes.stream()
				.map(restaurante -> cercanos.contains(restaurante)
						? respuesta(restaurante, distancias.get(restaurante.id()), tarifas)
						: respuesta(restaurante, EstadoCobertura.SIN_COBERTURA, null, null))
				.toList();
	}

	private boolean puedeTenerCobertura(Direccion direccion, RestauranteActivoDto restaurante, TarifasDto tarifas) {
		double coberturaMetros = tarifas.coberturaMaximaKm().doubleValue() * 1000;
		return direccion.getPunto().metrosEnLineaRectaHasta(punto(restaurante))
				<= coberturaMetros + MARGEN_LINEA_RECTA_METROS;
	}

	/** Por restaurante. Si el servicio de mapas falla, solo trae las que ya estaban guardadas. */
	private Map<Long, DistanciaRuta> distancias(Direccion direccion, List<RestauranteActivoDto> restaurantes) {
		Map<Long, DistanciaRuta> guardadas = new HashMap<>();
		distanciaRutaRepository.findByIdDireccionId(direccion.getId())
				.forEach(distancia -> guardadas.put(distancia.getRestauranteId(), distancia));

		Map<Long, DistanciaRuta> distancias = new HashMap<>();
		List<RestauranteActivoDto> faltantes = new ArrayList<>();
		for (RestauranteActivoDto restaurante : restaurantes) {
			DistanciaRuta guardada = guardadas.get(restaurante.id());
			if (guardada != null && guardada.esEntre(direccion.getPunto(), punto(restaurante))) {
				distancias.put(restaurante.id(), guardada);
			} else {
				faltantes.add(restaurante);
			}
		}
		if (!faltantes.isEmpty()) {
			consultarRutas(direccion, faltantes)
					.forEach(distancia -> distancias.put(distancia.getRestauranteId(), distancia));
		}
		return distancias;
	}

	private List<DistanciaRuta> consultarRutas(Direccion direccion, List<RestauranteActivoDto> restaurantes) {
		List<Optional<BigDecimal>> metros;
		try {
			metros = mapasService.distanciasDeRuta(restaurantes.stream().map(this::punto).toList(),
					direccion.getPunto());
		} catch (ServicioNoDisponibleException e) {
			return List.of();
		}
		List<DistanciaRuta> nuevas = new ArrayList<>();
		for (int i = 0; i < restaurantes.size(); i++) {
			RestauranteActivoDto restaurante = restaurantes.get(i);
			nuevas.add(new DistanciaRuta(new DistanciaRutaId(direccion.getId(), restaurante.id()),
					direccion.getPunto(), punto(restaurante), metros.get(i).orElse(null)));
		}
		guardar(nuevas);
		return nuevas;
	}

	private void guardar(List<DistanciaRuta> distancias) {
		try {
			distanciaRutaRepository.saveAll(distancias);
		} catch (DataIntegrityViolationException e) {
			// Otra consulta las guardó antes o se eliminó la dirección. El resultado de esta sigue siendo válido
		}
	}

	private CoberturaResponse respuesta(RestauranteActivoDto restaurante, DistanciaRuta distancia, TarifasDto tarifas) {
		if (distancia == null) {
			return respuesta(restaurante, EstadoCobertura.SIN_VERIFICAR, null, null);
		}
		if (distancia.getMetros().isEmpty()) {
			return respuesta(restaurante, EstadoCobertura.SIN_RUTA, null, null);
		}
		BigDecimal km = distancia.getMetros().get().movePointLeft(3);
		return tarifaService.calcularEnvio(km, tarifas)
				.map(costo -> respuesta(restaurante, EstadoCobertura.CON_COBERTURA, km, costo))
				.orElseGet(() -> respuesta(restaurante, EstadoCobertura.SIN_COBERTURA, km, null));
	}

	private CoberturaResponse respuesta(RestauranteActivoDto restaurante, EstadoCobertura estado, BigDecimal km,
			BigDecimal costo) {
		return new CoberturaResponse(restaurante.id(), restaurante.nombre(), estado, km, costo);
	}

	private Punto punto(RestauranteActivoDto restaurante) {
		return new Punto(restaurante.punto().latitud(), restaurante.punto().longitud());
	}

}
