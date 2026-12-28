package com.juanfedevmaster.app.pideya.calificaciones.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.calificaciones.dto.CalificacionRequest;
import com.juanfedevmaster.app.pideya.calificaciones.dto.CalificacionResponse;
import com.juanfedevmaster.app.pideya.calificaciones.dto.ComentariosResponse;
import com.juanfedevmaster.app.pideya.calificaciones.service.CalificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cliente")
@Tag(name = "Calificaciones", description = "Calificar pedidos y leer comentarios")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class CalificacionController {

	private final CalificacionService calificacionService;

	public CalificacionController(CalificacionService calificacionService) {
		this.calificacionService = calificacionService;
	}

	@PostMapping(path = "/pedidos/{id}/calificaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Calificar un pedido",
			description = "Una sola vez y solo si fue entregado. No se edita ni se borra.")
	@ApiResponse(responseCode = "201", description = "Calificación guardada")
	@ApiResponse(responseCode = "400", description = "El puntaje o el comentario no son válidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no está entregado o ya se calificó",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CalificacionResponse calificar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody CalificacionRequest datos) {
		return calificacionService.calificar(usuario.getId(), id, datos);
	}

	@GetMapping(path = "/pedidos/{id}/calificaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Calificación de un pedido propio")
	@ApiResponse(responseCode = "200", description = "Lista con la calificación, o vacía")
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<CalificacionResponse> consultar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return calificacionService.consultarPropia(usuario.getId(), id);
	}

	@GetMapping(path = "/restaurantes/{id}/calificaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Comentarios de un restaurante", description = "Anónimos y de 10 en 10.")
	@ApiResponse(responseCode = "200", description = "Promedio y página de comentarios. Vacía si es mayor que la última")
	@ApiResponse(responseCode = "400", description = "La página no es un número mayor que cero",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El restaurante no existe o está suspendido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ComentariosResponse comentarios(@PathVariable Long id, @RequestParam(defaultValue = "1") int pagina) {
		return calificacionService.comentarios(id, pagina);
	}

}
