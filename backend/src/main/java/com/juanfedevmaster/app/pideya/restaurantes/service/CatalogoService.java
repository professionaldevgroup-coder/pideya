package com.juanfedevmaster.app.pideya.restaurantes.service;

import com.juanfedevmaster.app.pideya.calificaciones.dto.PromedioDto;
import com.juanfedevmaster.app.pideya.calificaciones.service.CalificacionService;
import com.juanfedevmaster.app.pideya.direcciones.dto.CoberturaResponse;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.direcciones.service.CoberturaService;
import com.juanfedevmaster.app.pideya.direcciones.service.DireccionService;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CatalogoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.MenuCatalogoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteActivoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteCatalogoDto;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** Sin transacción propia, para no retener una conexión a la base mientras responde el servicio de mapas. */
@Service
public class CatalogoService {

	private final RestauranteService restauranteService;

	private final MenuService menuService;

	private final DireccionService direccionService;

	private final CoberturaService coberturaService;

	private final CalificacionService calificacionService;

	public CatalogoService(RestauranteService restauranteService, MenuService menuService,
			DireccionService direccionService, CoberturaService coberturaService,
			CalificacionService calificacionService) {
		this.restauranteService = restauranteService;
		this.menuService = menuService;
		this.direccionService = direccionService;
		this.coberturaService = coberturaService;
		this.calificacionService = calificacionService;
	}

	/** Los que llegan a la dirección o no se pudieron verificar. Primero los abiertos. */
	public List<CatalogoResponse> listar(Long usuarioId, Long direccionId) {
		List<CoberturaResponse> coberturas = coberturaService.consultarActivos(usuarioId, direccionId);
		Map<Long, RestauranteCatalogoDto> restaurantes = restauranteService.listarParaCatalogo().stream()
				.collect(Collectors.toMap(RestauranteCatalogoDto::id, Function.identity()));
		Map<Long, PromedioDto> promedios = calificacionService.promedios(restaurantes.keySet());
		return coberturas.stream()
				.filter(cobertura -> cobertura.estado() == EstadoCobertura.CON_COBERTURA
						|| cobertura.estado() == EstadoCobertura.SIN_VERIFICAR)
				.filter(cobertura -> restaurantes.containsKey(cobertura.restauranteId()))
				.map(cobertura -> respuesta(restaurantes.get(cobertura.restauranteId()), cobertura, promedios))
				.sorted(Comparator.comparing(CatalogoResponse::abierto).reversed())
				.toList();
	}

	public MenuCatalogoResponse consultarMenu(Long usuarioId, Long restauranteId, Long direccionId) {
		RestauranteCatalogoDto restaurante = restauranteService.consultarParaCatalogo(restauranteId);
		CoberturaResponse cobertura = null;
		if (direccionId != null) {
			Direccion direccion = direccionService.buscarPropia(usuarioId, direccionId);
			cobertura = coberturaService.calcular(direccion,
					List.of(new RestauranteActivoDto(restaurante.id(), restaurante.nombre(), restaurante.punto())))
					.getFirst();
		}
		return new MenuCatalogoResponse(
				respuesta(restaurante, cobertura, calificacionService.promedios(List.of(restauranteId))),
				menuService.consultarPublico(restauranteId));
	}

	private CatalogoResponse respuesta(RestauranteCatalogoDto restaurante, CoberturaResponse cobertura,
			Map<Long, PromedioDto> promedios) {
		return new CatalogoResponse(restaurante.id(), restaurante.nombre(), restaurante.descripcion(),
				restaurante.tipoComida(), restaurante.pedidoMinimo(), restaurante.abierto(),
				cobertura == null ? null : cobertura.estado(),
				cobertura == null ? null : cobertura.distanciaKm(),
				cobertura == null ? null : cobertura.costoEnvio(),
				promedios.getOrDefault(restaurante.id(), CalificacionService.SIN_CALIFICACIONES));
	}

}
