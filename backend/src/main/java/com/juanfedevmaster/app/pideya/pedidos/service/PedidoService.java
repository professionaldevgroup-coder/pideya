package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.carrito.dto.ProductoRepetidoDto;
import com.juanfedevmaster.app.pideya.carrito.service.CarritoService;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.EstadoCambiadoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.pagos.domain.ResultadoPago;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import com.juanfedevmaster.app.pideya.pagos.service.PagoService;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.LineaPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.ResponsableCancelacion;
import com.juanfedevmaster.app.pideya.pedidos.dto.CambioEstadoResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.CancelacionResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.LineaPedidoResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.MisPedidosResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoFilaDto;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRepetibleDto;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoResumenResponse;
import com.juanfedevmaster.app.pideya.pedidos.repository.PedidoRepository;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import com.juanfedevmaster.app.pideya.tarifas.service.CuponService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Guarda, cobra y consulta pedidos. Todo se limita al cliente de la sesión: lo ajeno responde como inexistente. */
@Service
@Transactional
public class PedidoService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final int POR_PAGINA = 10;

	private static final int PAGINA_MAXIMA = 1_000_000;

	private final PedidoRepository pedidoRepository;

	private final PagoService pagoService;

	private final CuponService cuponService;

	private final CarritoService carritoService;

	private final CancelacionService cancelacionService;

	private final Clock reloj;

	private final AvisoPedidoService avisoPedidoService;

	private final RestauranteService restauranteService;

	public PedidoService(PedidoRepository pedidoRepository, PagoService pagoService, CuponService cuponService,
			CarritoService carritoService, CancelacionService cancelacionService, Clock reloj,
			AvisoPedidoService avisoPedidoService, RestauranteService restauranteService) {
		this.restauranteService = restauranteService;
		this.pedidoRepository = pedidoRepository;
		this.pagoService = pagoService;
		this.cuponService = cuponService;
		this.carritoService = carritoService;
		this.cancelacionService = cancelacionService;
		this.reloj = reloj;
		this.avisoPedidoService = avisoPedidoService;
	}

	@Transactional(readOnly = true)
	public PedidoResponse consultar(Long usuarioId, Long id) {
		return respuesta(pedidoRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::inexistente));
	}

	@Transactional(readOnly = true)
	public MisPedidosResponse listar(Long usuarioId, int pagina) {
		if (pagina < 1) {
			throw new DatoInvalidoException("pagina", "La página no existe");
		}
		// Con un número enorme, la posición en la base se desbordaría
		int indice = Math.min(pagina, PAGINA_MAXIMA) - 1;
		Page<PedidoFilaDto> filas = pedidoRepository.delCliente(usuarioId, PageRequest.of(indice, POR_PAGINA));
		return new MisPedidosResponse(filas.stream()
				.map(fila -> new PedidoResumenResponse(fila.id(), fila.estado(), fila.restauranteNombre(),
						LocalDateTime.ofInstant(fila.creadoEn(), BOGOTA), fila.total()))
				.toList(), pagina, filas.getTotalPages());
	}

	@Transactional(readOnly = true)
	public PedidoRepetibleDto consultarParaRepetir(Long usuarioId, Long id) {
		Pedido pedido = pedidoRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::inexistente);
		EstadoPedido estado = pedido.getEstado();
		if (estado != EstadoPedido.ENTREGADO && estado != EstadoPedido.CANCELADO) {
			throw new EstadoCambiadoException("Solo puedes repetir pedidos entregados o cancelados.", estado.name());
		}
		return new PedidoRepetibleDto(pedido.getContenido().restauranteId(), pedido.getLineas().stream()
				.map(linea -> new ProductoRepetidoDto(linea.getProductoId(), linea.getNombreProducto(),
						linea.getPrecio(), linea.getCantidad(), linea.getNota()))
				.toList());
	}

	@Transactional(readOnly = true)
	public void exigirPropio(Long usuarioId, Long id) {
		pedidoRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::inexistente);
	}

	/** Para calificar: devuelve el restaurante del pedido propio ya entregado. */
	@Transactional(readOnly = true)
	public Long restauranteDeEntregado(Long usuarioId, Long id) {
		Pedido pedido = pedidoRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::inexistente);
		EstadoPedido estado = pedido.getEstado();
		if (estado != EstadoPedido.ENTREGADO) {
			throw new EstadoCambiadoException("Solo puedes calificar pedidos entregados.", estado.name());
		}
		return pedido.getContenido().restauranteId();
	}

	/** Un cliente tiene máximo un pedido sin pagar: si ya existe, se actualiza. */
	public PedidoResponse guardarSinPagar(Long usuarioId, ContenidoPedido contenido, List<LineaPedido> lineas) {
		Pedido pedido = pedidoRepository.findConBloqueoByUsuarioIdAndEstado(usuarioId, EstadoPedido.CREADO)
				.orElseGet(() -> new Pedido(usuarioId, ahora()));
		pedido.cambiarContenido(contenido, lineas);
		try {
			return respuesta(pedidoRepository.saveAndFlush(pedido));
		} catch (DataIntegrityViolationException e) {
			// Otra petición del mismo cliente lo creó antes
			throw new ConflictoException("pedido", "Tu pedido cambió mientras tanto. Intenta de nuevo.");
		}
	}

	/**
	 * Cobra una sola vez, y solo si el pedido es igual al que se acaba de calcular. El intento queda en la respuesta
	 * aunque no se apruebe: lanzar una excepción aquí lo borraría con la transacción.
	 * Los bloqueos van siempre en el mismo orden: primero el pedido, después el cupón
	 * y por último la cuenta del restaurante.
	 */
	public PedidoResponse cobrar(Long usuarioId, Long id, ContenidoPedido contenido, List<LineaPedido> lineas,
			TarjetaDto tarjeta) {
		Pedido pedido = pedidoRepository.findConBloqueoByIdAndUsuarioId(id, usuarioId)
				.orElseThrow(this::inexistente);
		if (!pedido.estaSinPagar()) {
			return respuesta(pedido);
		}
		if (!pedido.contiene(contenido, lineas)) {
			throw new ConflictoException("pedido", "Tu pedido cambió. Revisa el resumen antes de pagar.");
		}
		Long cuponId = contenido.cuponId();
		if (cuponId != null) {
			cuponService.bloquearParaPagar(cuponId, usuarioId, contenido.subtotal());
		}
		restauranteService.retenerParaCobrar(contenido.restauranteId());
		if (pagoService.cobrar(id, contenido.total(), tarjeta).resultado() == ResultadoPago.APROBADO) {
			pedido.pagar(ahora());
			avisoPedidoService.avisar(pedido);
			if (cuponId != null) {
				cuponService.registrarUso(cuponId, usuarioId, id);
			}
			carritoService.vaciar(usuarioId);
		}
		return respuesta(pedido);
	}

	/** Solo cancela si el pedido sigue en el estado que el cliente vio: así no cancela sin saber que ya lo aceptaron. */
	public PedidoResponse cancelar(Long usuarioId, Long id, EstadoPedido estadoVisto) {
		Pedido pedido = pedidoRepository.findConBloqueoByIdAndUsuarioId(id, usuarioId)
				.orElseThrow(this::inexistente);
		EstadoPedido estado = pedido.getEstado();
		if (!estado.puedePasarA(EstadoPedido.CANCELADO)) {
			throw new EstadoCambiadoException("Ya no puedes cancelar: tu pedido está " + estado.getNombre() + ".",
					estado.name());
		}
		if (estado != estadoVisto) {
			throw new EstadoCambiadoException("Tu pedido cambió: ahora está " + estado.getNombre()
					+ ". Si todavía quieres, cancélalo de nuevo.", estado.name());
		}
		cancelacionService.cancelar(pedido, ResponsableCancelacion.CLIENTE, null);
		return respuesta(pedido);
	}

	/** Los pagados que el restaurante todavía no ha despachado. */
	@Transactional(readOnly = true)
	public long contarPorDespachar(Long restauranteId) {
		return pedidoRepository.countByContenidoRestauranteIdAndEstadoIn(restauranteId,
				List.of(EstadoPedido.PAGADO, EstadoPedido.ACEPTADO, EstadoPedido.EN_PREPARACION));
	}

	/** Sin fracciones menores al milisegundo: la base las recorta y la hora cambiaría al consultar de nuevo. */
	private Instant ahora() {
		return reloj.instant().truncatedTo(ChronoUnit.MILLIS);
	}

	private NoEncontradoException inexistente() {
		return new NoEncontradoException("El pedido no existe");
	}

	private PedidoResponse respuesta(Pedido pedido) {
		ContenidoPedido contenido = pedido.getContenido();
		return new PedidoResponse(pedido.getId(), pedido.getEstado(), contenido.restauranteNombre(),
				contenido.direccionId(), contenido.direccion(), contenido.indicaciones(),
				new PuntoDto(contenido.latitud(), contenido.longitud()), contenido.distanciaKm(),
				contenido.tiempoEstimadoMinutos(), lineas(pedido),
				contenido.subtotal(), contenido.costoEnvio(), contenido.descuento(), contenido.cuponCodigo(),
				contenido.total(),
				pedido.getCambiosEstado().stream()
						.map(cambio -> new CambioEstadoResponse(cambio.getEstado(),
								LocalDateTime.ofInstant(cambio.getFecha(), BOGOTA)))
						.toList(),
				pagoService.listar(pedido.getId()), pedido.getEstado().puedePasarA(EstadoPedido.CANCELADO),
				cancelacion(pedido), pagoService.consultarReembolso(pedido.getId()).orElse(null));
	}

	static CancelacionResponse cancelacion(Pedido pedido) {
		return pedido.getCanceladoPor() == null
				? null
				: new CancelacionResponse(pedido.getCanceladoPor(), pedido.getMotivoCancelacion());
	}

	static List<LineaPedidoResponse> lineas(Pedido pedido) {
		return pedido.getLineas().stream()
				.map(linea -> new LineaPedidoResponse(linea.getNombreProducto(), linea.getPrecio(),
						linea.getCantidad(), linea.getNota(), linea.getValor()))
				.toList();
	}

}
