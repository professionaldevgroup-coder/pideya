package com.juanfedevmaster.app.pideya.notificaciones.service;

import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.notificaciones.domain.Notificacion;
import com.juanfedevmaster.app.pideya.notificaciones.dto.NoLeidasResponse;
import com.juanfedevmaster.app.pideya.notificaciones.dto.NotificacionResponse;
import com.juanfedevmaster.app.pideya.notificaciones.dto.NotificacionesResponse;
import com.juanfedevmaster.app.pideya.notificaciones.repository.NotificacionRepository;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Cada usuario ve y marca solo las suyas: las ajenas responden como inexistentes. */
@Service
@Transactional
public class NotificacionService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final int POR_PAGINA = 10;

	private static final int PAGINA_MAXIMA = 1_000_000;

	private final NotificacionRepository notificacionRepository;

	private final Clock reloj;

	public NotificacionService(NotificacionRepository notificacionRepository, Clock reloj) {
		this.notificacionRepository = notificacionRepository;
		this.reloj = reloj;
	}

	/** Va en la transacción del cambio que avisa: si ese cambio se deshace, el aviso también. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void registrar(Long usuarioId, Long pedidoId, EstadoPedido estado, String mensaje) {
		notificacionRepository.save(new Notificacion(usuarioId, pedidoId, estado, mensaje, reloj.instant()));
	}

	@Transactional(readOnly = true)
	public NotificacionesResponse listar(Long usuarioId, int pagina) {
		if (pagina < 1) {
			throw new DatoInvalidoException("pagina", "La página no existe");
		}
		Page<Notificacion> encontradas = notificacionRepository.findByUsuarioId(usuarioId, PageRequest.of(
				Math.min(pagina, PAGINA_MAXIMA) - 1, POR_PAGINA, Sort.by(Sort.Direction.DESC, "creadaEn", "id")));
		return new NotificacionesResponse(encontradas.stream().map(this::respuesta).toList(), pagina,
				encontradas.getTotalPages());
	}

	@Transactional(readOnly = true)
	public NoLeidasResponse contarNoLeidas(Long usuarioId) {
		return new NoLeidasResponse(notificacionRepository.countByUsuarioIdAndLeidaFalse(usuarioId));
	}

	public void marcarLeida(Long usuarioId, Long id) {
		notificacionRepository.findByIdAndUsuarioId(id, usuarioId)
				.orElseThrow(() -> new NoEncontradoException("La notificación no existe"))
				.marcarLeida();
	}

	public void marcarTodasLeidas(Long usuarioId) {
		notificacionRepository.marcarTodasLeidas(usuarioId);
	}

	private NotificacionResponse respuesta(Notificacion notificacion) {
		return new NotificacionResponse(notificacion.getId(), notificacion.getPedidoId(), notificacion.getEstado(),
				notificacion.getMensaje(), LocalDateTime.ofInstant(notificacion.getCreadaEn(), BOGOTA),
				notificacion.isLeida());
	}

}
