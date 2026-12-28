package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.carrito.dto.CarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.ResumenResponse;
import com.juanfedevmaster.app.pideya.carrito.service.ResumenService;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.EstadoCambiadoException;
import com.juanfedevmaster.app.pideya.compartido.error.PagoRechazadoException;
import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.direcciones.service.DireccionService;
import com.juanfedevmaster.app.pideya.pagos.domain.ResultadoPago;
import com.juanfedevmaster.app.pideya.pagos.dto.PagoResponse;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.LineaPedido;
import com.juanfedevmaster.app.pideya.pedidos.dto.PagoRequest;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRequest;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteCarritoDto;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponAplicadoDto;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Convierte el carrito en un pedido y lo paga. Sin transacción propia, para no retener una conexión a la base
 * mientras responde el servicio de mapas.
 */
@Service
public class CompraService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final DateTimeFormatter MES_Y_ANIO = DateTimeFormatter.ofPattern("MM/yy");

	private final ResumenService resumenService;

	private final DireccionService direccionService;

	private final RestauranteService restauranteService;

	private final PedidoService pedidoService;

	private final Clock reloj;

	public CompraService(ResumenService resumenService, DireccionService direccionService,
			RestauranteService restauranteService, PedidoService pedidoService, Clock reloj) {
		this.resumenService = resumenService;
		this.direccionService = direccionService;
		this.restauranteService = restauranteService;
		this.pedidoService = pedidoService;
		this.reloj = reloj;
	}

	public PedidoResponse continuar(Long usuarioId, PedidoRequest datos) {
		Compra compra = calcular(usuarioId, datos.direccionId(), datos.total());
		return pedidoService.guardarSinPagar(usuarioId, compra.contenido(), compra.lineas());
	}

	/** Repetir el pago de un pedido ya pagado devuelve el mismo pedido, sin cobrar otra vez. */
	public PedidoResponse pagar(Long usuarioId, Long id, PagoRequest datos) {
		PedidoResponse pedido = pedidoService.consultar(usuarioId, id);
		if (pedido.estado() != EstadoPedido.CREADO) {
			return yaPagado(pedido);
		}
		if (YearMonth.parse(datos.vencimiento(), MES_Y_ANIO).isBefore(YearMonth.now(reloj.withZone(BOGOTA)))) {
			throw new DatoInvalidoException("vencimiento", "La tarjeta está vencida");
		}
		Compra compra;
		try {
			compra = calcular(usuarioId, pedido.direccionId(), datos.total());
		} catch (ConflictoException e) {
			// Una petición simultánea pudo pagarlo, y por eso el carrito ya está vacío
			PedidoResponse actual = pedidoService.consultar(usuarioId, id);
			if (actual.estado() != EstadoPedido.CREADO) {
				return yaPagado(actual);
			}
			throw e;
		}
		TarjetaDto tarjeta = new TarjetaDto(datos.numero(), datos.titular(), datos.vencimiento(), datos.codigo());
		PedidoResponse cobrado = pedidoService.cobrar(usuarioId, id, compra.contenido(), compra.lineas(), tarjeta);
		if (cobrado.estado() == EstadoPedido.CREADO) {
			throw pagoFallido(cobrado.pagos().getLast());
		}
		return yaPagado(cobrado);
	}

	/** El cliente pudo cancelarlo, incluso mientras se pagaba. */
	private PedidoResponse yaPagado(PedidoResponse pedido) {
		if (pedido.estado() == EstadoPedido.CANCELADO) {
			throw new EstadoCambiadoException("Este pedido está cancelado. No se hizo ningún cobro nuevo.",
					pedido.estado().name());
		}
		return pedido;
	}

	/** Valida todo otra vez con los datos de este momento. El total es el que vio el cliente. */
	private Compra calcular(Long usuarioId, Long direccionId, BigDecimal total) {
		if (direccionId == null) {
			throw new ConflictoException("direccion", "La dirección de tu pedido ya no existe. Elige otra.");
		}
		ResumenResponse resumen = resumenService.consultar(usuarioId, direccionId);
		CarritoResponse carrito = resumen.carrito();
		if (carrito.lineas().isEmpty()) {
			throw new ConflictoException("carrito", "Tu carrito está vacío");
		}
		if (!resumen.impedimentos().isEmpty()) {
			throw new ConflictoException("carrito", String.join(". ", resumen.impedimentos()) + ".");
		}
		validarCobertura(resumen.estadoCobertura(), carrito.restauranteNombre());
		CuponAplicadoDto cupon = resumen.cupon();
		boolean descuenta = cupon != null && cupon.motivoRechazo() == null;
		if (resumen.total().compareTo(total) != 0) {
			String motivo = cupon == null || descuenta ? "" : " " + cupon.motivoRechazo() + ".";
			throw new ConflictoException("total", "El total de tu pedido cambió." + motivo + " Revísalo antes de pagar.");
		}
		Direccion direccion = direccionService.buscarPropia(usuarioId, direccionId);
		RestauranteCarritoDto restaurante = restauranteService.consultarParaCarrito(carrito.restauranteId());
		ContenidoPedido contenido = new ContenidoPedido(restaurante.id(), restaurante.nombre(),
				restaurante.punto().latitud(), restaurante.punto().longitud(), direccionId, direccion.getDireccion(),
				direccion.getIndicaciones(), direccion.getPunto().latitud(), direccion.getPunto().longitud(),
				resumen.distanciaKm(), resumen.minutosEstimados(), carrito.subtotal(), resumen.costoEnvio(),
				resumen.descuento(), descuenta ? cupon.id() : null, descuenta ? cupon.codigo() : null,
				resumen.total());
		List<LineaPedido> lineas = carrito.lineas().stream()
				.map(linea -> new LineaPedido(linea.productoId(), linea.nombre(), linea.precio(), linea.cantidad(),
						linea.nota()))
				.toList();
		return new Compra(contenido, lineas);
	}

	private void validarCobertura(EstadoCobertura estado, String restaurante) {
		switch (estado) {
			case CON_COBERTURA -> {
			}
			case SIN_COBERTURA, SIN_RUTA ->
				throw new ConflictoException("cobertura", restaurante + " no entrega en esta dirección");
			case SIN_VERIFICAR -> throw new ServicioNoDisponibleException(
					"No pudimos verificar la cobertura. No se hizo ningún cobro: intenta de nuevo.");
		}
	}

	private RuntimeException pagoFallido(PagoResponse intento) {
		return intento.resultado() == ResultadoPago.RECHAZADO
				? new PagoRechazadoException(intento.motivo())
				: new ServicioNoDisponibleException(intento.motivo());
	}

	private record Compra(ContenidoPedido contenido, List<LineaPedido> lineas) {
	}

}
