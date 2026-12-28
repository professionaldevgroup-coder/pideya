package com.juanfedevmaster.app.pideya.calificaciones.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.calificaciones.dto.ComentariosResponse;
import com.juanfedevmaster.app.pideya.calificaciones.service.CalificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurante/calificaciones")
@Tag(name = "Calificaciones del restaurante", description = "Comentarios recibidos")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class CalificacionRestauranteController {

	private final CalificacionService calificacionService;

	public CalificacionRestauranteController(CalificacionService calificacionService) {
		this.calificacionService = calificacionService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Comentarios de mi restaurante", description = "Anónimos y de 10 en 10.")
	@ApiResponse(responseCode = "200", description = "Promedio y página de comentarios propios")
	@ApiResponse(responseCode = "400", description = "La página no es un número mayor que cero",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La cuenta no tiene un restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ComentariosResponse comentarios(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@RequestParam(defaultValue = "1") int pagina) {
		return calificacionService.comentariosPropios(usuario.getId(), pagina);
	}

}
