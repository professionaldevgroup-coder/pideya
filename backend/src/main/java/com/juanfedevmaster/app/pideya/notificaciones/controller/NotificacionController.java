package com.juanfedevmaster.app.pideya.notificaciones.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.notificaciones.dto.NoLeidasResponse;
import com.juanfedevmaster.app.pideya.notificaciones.dto.NotificacionesResponse;
import com.juanfedevmaster.app.pideya.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/notificaciones")
@Tag(name = "Notificaciones", description = "Avisos del cliente o del restaurante con sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene notificaciones, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class NotificacionController {

	private final NotificacionService notificacionService;

	public NotificacionController(NotificacionService notificacionService) {
		this.notificacionService = notificacionService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Listar mis notificaciones", description = "De 10 en 10. Listarlas no las marca como leídas.")
	@ApiResponse(responseCode = "200", description = "Notificaciones de la página")
	@ApiResponse(responseCode = "400", description = "La página no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public NotificacionesResponse listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@RequestParam(defaultValue = "1") int pagina) {
		return notificacionService.listar(usuario.getId(), pagina);
	}

	@GetMapping(path = "/no-leidas", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Contar las no leídas", description = "Esta consulta no cuenta como actividad de la sesión.")
	@ApiResponse(responseCode = "200", description = "Cantidad sin leer")
	public NoLeidasResponse contarNoLeidas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return notificacionService.contarNoLeidas(usuario.getId());
	}

	@PostMapping(path = "/{id}/lecturas")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Marcar una como leída")
	@ApiResponse(responseCode = "204", description = "Quedó leída")
	@ApiResponse(responseCode = "404", description = "La notificación no existe o es de otro usuario",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void marcarLeida(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		notificacionService.marcarLeida(usuario.getId(), id);
	}

	@PostMapping(path = "/lecturas")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Marcar todas como leídas")
	@ApiResponse(responseCode = "204", description = "Quedaron todas leídas")
	public void marcarTodasLeidas(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		notificacionService.marcarTodasLeidas(usuario.getId());
	}

}
