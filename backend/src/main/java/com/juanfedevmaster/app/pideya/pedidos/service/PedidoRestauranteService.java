package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.compartido.config.EntregaProperties;
import com.juanfedevmaster.app.pideya.compartido.error.EstadoCambiadoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Recorrido;
import com.juanfedevmaster.app.pideya.pedidos.domain.ResponsableCancelacion;
import com.juanfedevmaster.app.pideya.pedidos.dto.AccionRestaurante;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRestauranteResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidosRestauranteResponse;
import com.juanfedevmaster.app.pideya.pedidos.repository.PedidoRepository;
import com.juanfedevmaster.app.pideya.pedidos.repository.RecorridoRepository;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lo que el restaurante de la sesión hace con sus pedidos. Los ajenos y los que nunca se pagaron responden como
 * inexistentes. No mira si está abierto o suspendido: siempre puede terminar los que ya tenía.
 */
@Service
@Transactional
public class PedidoRestauranteService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final Set<EstadoPedido> POR_ATENDER = Set.of(EstadoPedido.PAGADO, EstadoPedido.ACEPTADO,
			EstadoPedido.EN_PREPARACION, EstadoPedido.EN_CAMINO);

	private static final Set<EstadoPedido> TERMINADOS = Set.of(EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO);

	private static final Limit MAXIMO_TERMINADOS = Limit.of(50);

	private final PedidoRepository pedidoRepository;

	private final RecorridoRepository recorridoRepository;

	private final RestauranteService restauranteService;

	private final CancelacionService cancelacionService;

	private final PlazoRespuestaService plazoRespuestaService;

	private final EntregaProperties entrega;

	private final Clock reloj;

	private final AvisoPedidoService avisoPedidoService;

	public PedidoRestauranteService(PedidoRepository pedidoRepository, RecorridoRepository recorridoRepository,
			RestauranteService restauranteService, CancelacionService cancelacionService,
			PlazoRespuestaService plazoRespuestaService, EntregaProperties entrega, Clock reloj,
			AvisoPedidoService avisoPedidoService) {
		this.pedidoRepository = pedidoRepository;
		this.recorridoRepository = recorridoRepository;
		this.restauranteService = restauranteService;
		this.cancelacionService = cancelacionService;
		this.plazoRespuestaService = plazoRespuestaService;
		this.entrega = entrega;
		this.reloj = reloj;
		this.avisoPedidoService = avisoPedidoService;
	}

	@Transactional(readOnly = true)
	public PedidosRestauranteResponse listar(Long usuarioId) {
		Long restauranteId = restauranteService.consultarIdPropio(usuarioId);
		return new PedidosRestauranteResponse(
				pedidoRepository.pagadosMasAntiguosPrimero(restauranteId, POR_ATENDER).stream()
						.map(this::respuesta)
						.toList(),
				pedidoRepository.pagadosMasRecientesPrimero(restauranteId, TERMINADOS, MAXIMO_TERMINADOS).stream()
						.map(this::respuesta)
						.toList());
	}

	@Transactional(readOnly = true)
	public PedidoRestauranteResponse consultar(Long usuarioId, Long id) {
		return respuesta(pagado(pedidoRepository.findByIdAndContenidoRestauranteId(id,
				restauranteService.consultarIdPropio(usuarioId))));
	}

	public PedidoRestauranteResponse aceptar(Long usuarioId, Long id) {
		Pedido pedido = bloquear(usuarioId, id);
		exigirEsperandoRespuesta(pedido);
		pedido.aceptar(ahora());
		avisoPedidoService.avisar(pedido);
		return respuesta(pedido);
	}

	public PedidoRestauranteResponse rechazar(Long usuarioId, Long id, String motivo) {
		Pedido pedido = bloquear(usuarioId, id);
		exigirEsperandoRespuesta(pedido);
		cancelacionService.cancelar(pedido, ResponsableCancelacion.RESTAURANTE, motivo);
		return respuesta(pedido);
	}

	public PedidoRestauranteResponse preparar(Long usuarioId, Long id) {
		Pedido pedido = bloquear(usuarioId, id);
		exigirEstado(pedido, EstadoPedido.ACEPTADO);
		pedido.preparar(ahora());
		avisoPedidoService.avisar(pedido);
		return respuesta(pedido);
	}

	/** Sin bloquearlo. Al despachar se valida otra vez, porque puede cambiar mientras tanto. */
	@Transactional(readOnly = true)
	public ContenidoPedido consultarParaDespachar(Long usuarioId, Long id) {
		Pedido pedido = pagado(pedidoRepository.findByIdAndContenidoRestauranteId(id,
				restauranteService.consultarIdPropio(usuarioId)));
		exigirEstado(pedido, EstadoPedido.EN_PREPARACION);
		return pedido.getContenido();
	}

	/** La ruta es nula si no se pudo obtener. */
	public PedidoRestauranteResponse despachar(Long usuarioId, Long id, List<Punto> ruta) {
		Pedido pedido = bloquear(usuarioId, id);
		exigirEstado(pedido, EstadoPedido.EN_PREPARACION);
		pedido.despachar(ahora());
		avisoPedidoService.avisar(pedido);
		recorridoRepository.save(new Recorrido(id, entrega.velocidadSimuladaKmh(), ruta));
		return respuesta(pedido);
	}

	/** Otra acción sobre el mismo pedido espera, y después ve el estado que dejó esta. */
	private Pedido bloquear(Long usuarioId, Long id) {
		return pagado(pedidoRepository.findConBloqueoByIdAndContenidoRestauranteId(id,
				restauranteService.consultarIdPropio(usuarioId)));
	}

	private Pedido pagado(Optional<Pedido> encontrado) {
		return encontrado.filter(pedido -> pedido.getPagadoEn().isPresent()).orElseThrow(this::inexistente);
	}

	/** El plazo se revisa aquí porque la tarea que cancela los vencidos puede no haber pasado todavía. */
	private void exigirEsperandoRespuesta(Pedido pedido) {
		exigirEstado(pedido, EstadoPedido.PAGADO);
		if (plazoRespuestaService.vencio(pagadoEn(pedido))) {
			throw new EstadoCambiadoException("Se agotó el tiempo para responder este pedido. Se va a cancelar.",
					pedido.getEstado().name());
		}
	}

	private void exigirEstado(Pedido pedido, EstadoPedido esperado) {
		EstadoPedido estado = pedido.getEstado();
		if (estado != esperado) {
			throw new EstadoCambiadoException("No se puede: el pedido n.º " + pedido.getId() + " está "
					+ estado.getNombre() + ".", estado.name());
		}
	}

	private PedidoRestauranteResponse respuesta(Pedido pedido) {
		Instant pagadoEn = pagadoEn(pedido);
		Long segundosRestantes = pedido.getEstado() == EstadoPedido.PAGADO
				? plazoRespuestaService.segundosRestantes(pagadoEn)
				: null;
		return new PedidoRestauranteResponse(pedido.getId(), pedido.getEstado(),
				LocalDateTime.ofInstant(pagadoEn, BOGOTA), segundosRestantes, PedidoService.lineas(pedido),
				pedido.getContenido().total(), PedidoService.cancelacion(pedido), acciones(pedido));
	}

	private List<AccionRestaurante> acciones(Pedido pedido) {
		return switch (pedido.getEstado()) {
			case PAGADO -> plazoRespuestaService.vencio(pagadoEn(pedido))
					? List.of()
					: List.of(AccionRestaurante.ACEPTAR, AccionRestaurante.RECHAZAR);
			case ACEPTADO -> List.of(AccionRestaurante.PREPARAR);
			case EN_PREPARACION -> List.of(AccionRestaurante.DESPACHAR);
			case CREADO, EN_CAMINO, ENTREGADO, CANCELADO -> List.of();
		};
	}

	private Instant pagadoEn(Pedido pedido) {
		return pedido.getPagadoEn().orElseThrow();
	}

	private Instant ahora() {
		return reloj.instant().truncatedTo(ChronoUnit.MILLIS);
	}

	private NoEncontradoException inexistente() {
		return new NoEncontradoException("El pedido no existe");
	}

}
