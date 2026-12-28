package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.notificaciones.service.NotificacionService;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.ResponsableCancelacion;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * A quién se avisa cada cambio de estado. El cliente recibe todos; el restaurante, los pedidos pagados y las
 * cancelaciones de pedidos pagados que no hizo él.
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class AvisoPedidoService {

	private final NotificacionService notificacionService;

	private final RestauranteService restauranteService;

	public AvisoPedidoService(NotificacionService notificacionService, RestauranteService restauranteService) {
		this.notificacionService = notificacionService;
		this.restauranteService = restauranteService;
	}

	/** Se llama después de cambiar el estado, en la misma transacción. */
	public void avisar(Pedido pedido) {
		EstadoPedido estado = pedido.getEstado();
		if (estado == EstadoPedido.CREADO) {
			return;
		}
		notificacionService.registrar(pedido.getUsuarioId(), pedido.getId(), estado, mensajeCliente(pedido));
		if (estado == EstadoPedido.PAGADO) {
			avisarRestaurante(pedido, "Nuevo pedido n.º %d en %s por $%s.".formatted(pedido.getId(),
					pedido.getContenido().restauranteNombre(), enMiles(pedido.getContenido())));
		} else if (estado == EstadoPedido.CANCELADO && pedido.getPagadoEn().isPresent()
				&& pedido.getCanceladoPor() != ResponsableCancelacion.RESTAURANTE) {
			String texto = pedido.getCanceladoPor() == ResponsableCancelacion.CLIENTE
					? "El cliente canceló el pedido n.º %d de %s."
					: "El pedido n.º %d de %s venció sin respuesta y se canceló.";
			avisarRestaurante(pedido, texto.formatted(pedido.getId(), pedido.getContenido().restauranteNombre()));
		}
	}

	private void avisarRestaurante(Pedido pedido, String mensaje) {
		Long duenio = restauranteService.consultarIdUsuario(pedido.getContenido().restauranteId());
		notificacionService.registrar(duenio, pedido.getId(), pedido.getEstado(), mensaje);
	}

	private String mensajeCliente(Pedido pedido) {
		String numero = "Pedido n.º " + pedido.getId() + " de " + pedido.getContenido().restauranteNombre();
		if (pedido.getEstado() != EstadoPedido.CANCELADO) {
			return numero + ": " + pedido.getEstado().getNombre() + ".";
		}
		return switch (pedido.getCanceladoPor()) {
			case CLIENTE -> numero + ": lo cancelaste.";
			case RESTAURANTE -> numero + ": el restaurante lo rechazó. Motivo: " + pedido.getMotivoCancelacion();
			case SISTEMA -> numero + ": se canceló porque el restaurante no respondió a tiempo.";
		};
	}

	private String enMiles(ContenidoPedido contenido) {
		return NumberFormat.getIntegerInstance(Locale.of("es", "CO")).format(contenido.total());
	}

}
