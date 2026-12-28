package com.juanfedevmaster.app.pideya.seguimiento.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.dto.RecorridoDto;
import com.juanfedevmaster.app.pideya.seguimiento.dto.PosicionResponse;
import com.juanfedevmaster.app.pideya.seguimiento.service.SeguimientoService;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Las conexiones abiertas de todos los seguimientos. Una sola tarea les envía la posición. */
@Component
class ConexionesSeguimiento {

	private static final Logger LOG = LoggerFactory.getLogger(ConexionesSeguimiento.class);

	/** No vencen: terminan con la entrega, o cuando el cliente se va. */
	private static final long SIN_VENCIMIENTO = 0;

	private final Map<SseEmitter, Conexion> conexiones = new ConcurrentHashMap<>();

	private final SeguimientoService seguimientoService;

	private final UsuarioService usuarioService;

	ConexionesSeguimiento(SeguimientoService seguimientoService, UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
		this.seguimientoService = seguimientoService;
	}

	SseEmitter abrir(UsuarioAutenticado sesion, RecorridoDto recorrido) {
		SseEmitter conexion = new SseEmitter(SIN_VENCIMIENTO);
		conexion.onCompletion(() -> conexiones.remove(conexion));
		conexion.onError(causa -> conexiones.remove(conexion));
		enviar(conexion, "inicio", seguimientoService.inicio(recorrido));
		if (enviarPosicion(conexion, recorrido) == EstadoPedido.EN_CAMINO) {
			conexiones.put(conexion, new Conexion(sesion, recorrido));
		}
		return conexion;
	}

	@Scheduled(fixedDelayString = "${pideya.entrega.envio-posicion}")
	void enviarPosiciones() {
		conexiones.forEach((conexion, datos) -> {
			try {
				// La sesión se autorizó al abrir: después pudieron bloquear la cuenta
				if (usuarioService.sigueVigente(datos.sesion())) {
					enviarPosicion(conexion, datos.recorrido());
				} else {
					conexiones.remove(conexion);
					conexion.complete();
				}
			} catch (RuntimeException e) {
				LOG.error("No se pudo enviar la posición del pedido {}. Se intentará de nuevo.",
						datos.recorrido().pedidoId(), e);
			}
		});
	}

	/** Sin esto, el apagado espera a que terminen los recorridos. */
	@EventListener(ContextClosedEvent.class)
	void cerrarTodas() {
		conexiones.keySet().forEach(SseEmitter::complete);
	}

	private EstadoPedido enviarPosicion(SseEmitter conexion, RecorridoDto recorrido) {
		PosicionResponse posicion = seguimientoService.posicion(recorrido);
		enviar(conexion, "posicion", posicion);
		if (posicion.estado() == EstadoPedido.ENTREGADO) {
			conexiones.remove(conexion);
			conexion.complete();
		}
		return posicion.estado();
	}

	private void enviar(SseEmitter conexion, String evento, Object datos) {
		try {
			conexion.send(SseEmitter.event().name(evento).data(datos, MediaType.APPLICATION_JSON));
		} catch (IOException | IllegalStateException e) {
			// El cliente cerró la página o perdió la conexión
			conexiones.remove(conexion);
		}
	}

	private record Conexion(UsuarioAutenticado sesion, RecorridoDto recorrido) {
	}

}
