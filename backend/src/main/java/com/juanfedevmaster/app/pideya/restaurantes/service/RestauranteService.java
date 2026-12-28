package com.juanfedevmaster.app.pideya.restaurantes.service;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.restaurantes.domain.DiaSemana;
import com.juanfedevmaster.app.pideya.restaurantes.domain.EstadoRestaurante;
import com.juanfedevmaster.app.pideya.restaurantes.domain.Franja;
import com.juanfedevmaster.app.pideya.restaurantes.domain.Restaurante;
import com.juanfedevmaster.app.pideya.restaurantes.dto.DatosRestauranteRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.DiaHorarioDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.HorarioRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.MiRestauranteResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RegistroRestauranteRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteActivoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteCarritoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteCatalogoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteResponse;
import com.juanfedevmaster.app.pideya.restaurantes.repository.ProductoRepository;
import com.juanfedevmaster.app.pideya.restaurantes.repository.RestauranteRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RestauranteService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private final RestauranteRepository restauranteRepository;

	private final ProductoRepository productoRepository;

	private final UsuarioService usuarioService;

	private final Clock reloj;

	public RestauranteService(RestauranteRepository restauranteRepository, ProductoRepository productoRepository,
			UsuarioService usuarioService, Clock reloj) {
		this.restauranteRepository = restauranteRepository;
		this.productoRepository = productoRepository;
		this.usuarioService = usuarioService;
		this.reloj = reloj;
	}

	@Transactional(readOnly = true)
	public List<RestauranteResponse> listar() {
		List<Restaurante> restaurantes = restauranteRepository.findAll(Sort.by("nombre"));
		Map<Long, String> correos = usuarioService.correosDe(
				restaurantes.stream().map(Restaurante::getUsuarioId).toList());
		return restaurantes.stream()
				.map(restaurante -> respuesta(restaurante, correos.get(restaurante.getUsuarioId())))
				.toList();
	}

	/** Siempre tienen ubicación: se exige al activar y después no se puede quitar. */
	@Transactional(readOnly = true)
	public List<RestauranteActivoDto> listarActivos() {
		return visibles().stream()
				.map(restaurante -> new RestauranteActivoDto(restaurante.getId(), restaurante.getNombre(),
						new PuntoDto(restaurante.getLatitud(), restaurante.getLongitud())))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<RestauranteCatalogoDto> listarParaCatalogo() {
		return visibles().stream()
				.map(this::paraCatalogo)
				.toList();
	}

	/** Un suspendido o con la cuenta bloqueada responde como inexistente. */
	@Transactional(readOnly = true)
	public RestauranteCatalogoDto consultarParaCatalogo(Long id) {
		Restaurante restaurante = buscar(id);
		if (!recibePedidos(restaurante)) {
			throw new NoEncontradoException("El restaurante no existe");
		}
		return paraCatalogo(restaurante);
	}

	/** También los suspendidos y bloqueados: el carrito sigue mostrando lo que tenía de ellos. */
	@Transactional(readOnly = true)
	public RestauranteCarritoDto consultarParaCarrito(Long id) {
		Restaurante restaurante = buscar(id);
		PuntoDto punto = restaurante.tieneUbicacion()
				? new PuntoDto(restaurante.getLatitud(), restaurante.getLongitud())
				: null;
		return new RestauranteCarritoDto(restaurante.getId(), restaurante.getNombre(), restaurante.getPedidoMinimo(),
				estaAbiertoAhora(restaurante), recibePedidos(restaurante), punto);
	}

	/** Antes de cobrar. La cuenta no se puede bloquear hasta que termine la transacción de quien llama. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void retenerParaCobrar(Long id) {
		Restaurante restaurante = buscar(id);
		if (!usuarioService.retenerActiva(restaurante.getUsuarioId())) {
			throw new ConflictoException("carrito",
					restaurante.getNombre() + " no está recibiendo pedidos. No se hizo ningún cobro.");
		}
	}

	@Transactional(readOnly = true)
	public RestauranteResponse consultar(Long id) {
		return respuesta(buscar(id));
	}

	public RestauranteResponse registrar(RegistroRestauranteRequest registro) {
		String nombre = registro.datos().nombre().strip();
		if (restauranteRepository.existsByNombreIgnoreCase(nombre)) {
			throw nombreRepetido();
		}
		Long usuarioId = usuarioService.registrarRestaurante(nombre, registro.cuenta().correo(),
				registro.cuenta().contrasena());
		Restaurante restaurante = new Restaurante(usuarioId);
		aplicar(restaurante, registro.datos());
		return respuesta(guardar(restaurante));
	}

	public RestauranteResponse editar(Long id, DatosRestauranteRequest datos) {
		Restaurante restaurante = buscar(id);
		if (restauranteRepository.existsByNombreIgnoreCaseAndIdNot(datos.nombre().strip(), id)) {
			throw nombreRepetido();
		}
		aplicar(restaurante, datos);
		return respuesta(guardar(restaurante));
	}

	public RestauranteResponse cambiarEstado(Long id, EstadoRestaurante estado) {
		Restaurante restaurante = buscar(id);
		if (estado == EstadoRestaurante.ACTIVO && restaurante.getEstado() != EstadoRestaurante.ACTIVO) {
			validarActivacion(restaurante);
		}
		restaurante.cambiarEstado(estado);
		return respuesta(restaurante);
	}

	@Transactional(readOnly = true)
	public MiRestauranteResponse consultarPropio(Long usuarioId) {
		return propio(buscarPropio(usuarioId));
	}

	/** También funciona si está suspendido: puede terminar los pedidos que ya tenía. */
	@Transactional(readOnly = true)
	public Long consultarIdPropio(Long usuarioId) {
		return buscarPropio(usuarioId).getId();
	}

	@Transactional(readOnly = true)
	public Long consultarIdUsuario(Long restauranteId) {
		return buscar(restauranteId).getUsuarioId();
	}

	public MiRestauranteResponse guardarHorario(Long usuarioId, HorarioRequest horario) {
		Restaurante restaurante = buscarPropio(usuarioId);
		Map<DiaSemana, Franja> franjas = new EnumMap<>(DiaSemana.class);
		for (DiaHorarioDto dia : horario.dias()) {
			String campo = dia.dia().name();
			if (dia.apertura() == null || dia.cierre() == null) {
				throw new DatoInvalidoException(campo, "Escribe la hora de apertura y la de cierre");
			}
			if (dia.apertura().equals(dia.cierre())) {
				throw new DatoInvalidoException(campo, "La apertura y el cierre no pueden ser iguales");
			}
			if (franjas.put(dia.dia(), new Franja(dia.apertura(), dia.cierre())) != null) {
				throw new DatoInvalidoException(campo, "El día está repetido");
			}
		}
		restaurante.cambiarHorario(franjas);
		return propio(restaurante);
	}

	/** El restaurante de la cuenta con la sesión iniciada. */
	Restaurante buscarPropio(Long usuarioId) {
		return restauranteRepository.findByUsuarioId(usuarioId)
				.orElseThrow(() -> new NoEncontradoException("Todavía no tienes un restaurante registrado"));
	}

	private List<Restaurante> visibles() {
		Set<Long> bloqueados = usuarioService.idsBloqueados();
		return restauranteRepository.findByEstadoOrderByNombre(EstadoRestaurante.ACTIVO).stream()
				.filter(restaurante -> !bloqueados.contains(restaurante.getUsuarioId()))
				.toList();
	}

	private boolean recibePedidos(Restaurante restaurante) {
		return restaurante.getEstado() == EstadoRestaurante.ACTIVO
				&& !usuarioService.estaBloqueado(restaurante.getUsuarioId());
	}

	private Restaurante buscar(Long id) {
		return restauranteRepository.findById(id)
				.orElseThrow(() -> new NoEncontradoException("El restaurante no existe"));
	}

	private void aplicar(Restaurante restaurante, DatosRestauranteRequest datos) {
		restaurante.cambiarDatos(datos.nombre().strip(), datos.descripcion().strip(), datos.tipoComida(),
				datos.telefono(), datos.direccion().strip(), datos.pedidoMinimo());
		if (datos.punto() != null) {
			restaurante.ubicar(datos.punto().latitud(), datos.punto().longitud());
		}
	}

	private Restaurante guardar(Restaurante restaurante) {
		try {
			return restauranteRepository.saveAndFlush(restaurante);
		} catch (DataIntegrityViolationException e) {
			// Otro restaurante tomó el nombre entre la consulta y el guardado
			throw nombreRepetido();
		}
	}

	private void validarActivacion(Restaurante restaurante) {
		List<String> faltantes = new ArrayList<>();
		if (!restaurante.tieneUbicacion()) {
			faltantes.add("la ubicación");
		}
		if (restaurante.getHorario().isEmpty()) {
			faltantes.add("un horario con al menos un día abierto");
		}
		if (!productoRepository.existsByRestauranteIdAndDisponibleTrue(restaurante.getId())) {
			faltantes.add("al menos un producto disponible");
		}
		if (!faltantes.isEmpty()) {
			throw new ConflictoException("estado",
					"No se puede activar. Falta: " + String.join(", ", faltantes) + ".");
		}
	}

	private MiRestauranteResponse propio(Restaurante restaurante) {
		boolean activo = restaurante.getEstado() == EstadoRestaurante.ACTIVO;
		boolean hayProductos = productoRepository.existsByRestauranteIdAndDisponibleTrue(restaurante.getId());
		List<String> avisos = new ArrayList<>();
		if (!activo) {
			avisos.add("Tu restaurante está suspendido. Puedes seguir editando tu menú y tu horario.");
		} else if (!hayProductos) {
			avisos.add("No tienes productos disponibles: no pueden hacerte pedidos.");
		}
		List<DiaHorarioDto> horario = restaurante.getHorario().entrySet().stream()
				.map(dia -> new DiaHorarioDto(dia.getKey(), dia.getValue().apertura(), dia.getValue().cierre()))
				.toList();
		return new MiRestauranteResponse(restaurante.getNombre(), restaurante.getDescripcion(),
				restaurante.getTipoComida(), restaurante.getTelefono(), restaurante.getDireccion(),
				restaurante.getPedidoMinimo(), restaurante.getEstado(), horario,
				estaAbiertoAhora(restaurante),
				activo && hayProductos, avisos);
	}

	private RestauranteCatalogoDto paraCatalogo(Restaurante restaurante) {
		return new RestauranteCatalogoDto(restaurante.getId(), restaurante.getNombre(), restaurante.getDescripcion(),
				restaurante.getTipoComida(), restaurante.getPedidoMinimo(), estaAbiertoAhora(restaurante),
				new PuntoDto(restaurante.getLatitud(), restaurante.getLongitud()));
	}

	private boolean estaAbiertoAhora(Restaurante restaurante) {
		return restaurante.estaAbierto(LocalDateTime.ofInstant(reloj.instant(), BOGOTA));
	}

	private RestauranteResponse respuesta(Restaurante restaurante) {
		Long usuarioId = restaurante.getUsuarioId();
		return respuesta(restaurante, usuarioService.correosDe(List.of(usuarioId)).get(usuarioId));
	}

	private RestauranteResponse respuesta(Restaurante restaurante, String correo) {
		PuntoDto punto = restaurante.tieneUbicacion()
				? new PuntoDto(restaurante.getLatitud(), restaurante.getLongitud())
				: null;
		return new RestauranteResponse(restaurante.getId(), restaurante.getNombre(), restaurante.getDescripcion(),
				restaurante.getTipoComida(), restaurante.getTelefono(), restaurante.getDireccion(),
				restaurante.getPedidoMinimo(), punto, restaurante.getEstado(), correo);
	}

	private ConflictoException nombreRepetido() {
		return new ConflictoException("nombre", "Ya existe un restaurante con este nombre");
	}

}
