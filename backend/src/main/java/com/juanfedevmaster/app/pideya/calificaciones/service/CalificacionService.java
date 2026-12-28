package com.juanfedevmaster.app.pideya.calificaciones.service;

import com.juanfedevmaster.app.pideya.calificaciones.domain.Calificacion;
import com.juanfedevmaster.app.pideya.calificaciones.dto.CalificacionRequest;
import com.juanfedevmaster.app.pideya.calificaciones.dto.CalificacionResponse;
import com.juanfedevmaster.app.pideya.calificaciones.dto.ComentariosResponse;
import com.juanfedevmaster.app.pideya.calificaciones.dto.PromedioDto;
import com.juanfedevmaster.app.pideya.calificaciones.repository.CalificacionRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.pedidos.service.PedidoService;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CalificacionService {

	public static final PromedioDto SIN_CALIFICACIONES = new PromedioDto(null, 0, 0);

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final int POR_PAGINA = 10;

	private static final int PAGINA_MAXIMA = 1_000_000;

	private final CalificacionRepository calificacionRepository;

	private final PedidoService pedidoService;

	private final RestauranteService restauranteService;

	private final Clock reloj;

	public CalificacionService(CalificacionRepository calificacionRepository, PedidoService pedidoService,
			RestauranteService restauranteService, Clock reloj) {
		this.calificacionRepository = calificacionRepository;
		this.pedidoService = pedidoService;
		this.restauranteService = restauranteService;
		this.reloj = reloj;
	}

	public CalificacionResponse calificar(Long usuarioId, Long pedidoId, CalificacionRequest datos) {
		Long restauranteId = pedidoService.restauranteDeEntregado(usuarioId, pedidoId);
		if (calificacionRepository.existsByPedidoId(pedidoId)) {
			throw yaCalificado();
		}
		try {
			return respuesta(calificacionRepository.saveAndFlush(new Calificacion(pedidoId, restauranteId,
					datos.puntaje().intValueExact(), datos.comentario(), reloj.instant())));
		} catch (DataIntegrityViolationException e) {
			// Otro envío del mismo pedido se guardó entre la consulta y el guardado
			throw yaCalificado();
		}
	}

	/** Vacía si todavía no la tiene. */
	@Transactional(readOnly = true)
	public List<CalificacionResponse> consultarPropia(Long usuarioId, Long pedidoId) {
		pedidoService.exigirPropio(usuarioId, pedidoId);
		return calificacionRepository.findByPedidoId(pedidoId).map(this::respuesta).stream().toList();
	}

	/** Un restaurante suspendido responde como inexistente. */
	@Transactional(readOnly = true)
	public ComentariosResponse comentarios(Long restauranteId, int pagina) {
		restauranteService.consultarParaCatalogo(restauranteId);
		return pagina(restauranteId, pagina);
	}

	/** También si está suspendido. */
	@Transactional(readOnly = true)
	public ComentariosResponse comentariosPropios(Long usuarioId, int pagina) {
		return pagina(restauranteService.consultarIdPropio(usuarioId), pagina);
	}

	/** Solo trae los restaurantes que tienen calificaciones. */
	@Transactional(readOnly = true)
	public Map<Long, PromedioDto> promedios(Collection<Long> restauranteIds) {
		return calificacionRepository.sumar(restauranteIds).stream()
				.collect(Collectors.toMap(suma -> suma.restauranteId(),
						suma -> new PromedioDto(promedio(suma.suma(), suma.cantidad()), suma.cantidad(),
								suma.conComentario())));
	}

	private static BigDecimal promedio(long suma, long cantidad) {
		return BigDecimal.valueOf(suma).divide(BigDecimal.valueOf(cantidad), 1, RoundingMode.HALF_UP);
	}

	private ComentariosResponse pagina(Long restauranteId, int pagina) {
		if (pagina < 1) {
			throw new DatoInvalidoException("pagina", "La página no existe");
		}
		// Con un número enorme, la posición en la base se desbordaría
		Page<Calificacion> calificaciones = calificacionRepository
				.findByRestauranteIdAndComentarioNotNullOrderByCreadaEnDescIdDesc(restauranteId,
						PageRequest.of(Math.min(pagina, PAGINA_MAXIMA) - 1, POR_PAGINA));
		return new ComentariosResponse(
				promedios(List.of(restauranteId)).getOrDefault(restauranteId, SIN_CALIFICACIONES),
				calificaciones.stream().map(this::respuesta).toList(), pagina, calificaciones.getTotalPages());
	}

	private CalificacionResponse respuesta(Calificacion calificacion) {
		return new CalificacionResponse(calificacion.getPuntaje(), calificacion.getComentario(),
				LocalDate.ofInstant(calificacion.getCreadaEn(), BOGOTA));
	}

	private ConflictoException yaCalificado() {
		return new ConflictoException("calificacion", "Ya calificaste este pedido");
	}

}
