package com.juanfedevmaster.app.pideya.acceso.controller;

import com.juanfedevmaster.app.pideya.acceso.dto.RecuperacionRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.RestablecimientoRequest;
import com.juanfedevmaster.app.pideya.acceso.service.RecuperacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Recuperación", description = "Recuperación de la contraseña")
public class RecuperacionController {

	private final RecuperacionService recuperacionService;

	public RecuperacionController(RecuperacionService recuperacionService) {
		this.recuperacionService = recuperacionService;
	}

	@PostMapping("/recuperaciones")
	@ResponseStatus(HttpStatus.ACCEPTED)
	@SecurityRequirements
	@Operation(summary = "Solicita recuperar la contraseña",
			description = "Envía un enlace si el correo está registrado. La respuesta no dice si lo está.")
	@ApiResponse(responseCode = "202", description = "La solicitud fue recibida")
	@ApiResponse(responseCode = "400", description = "El correo falta o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403", description = "Falta el token CSRF o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void solicitar(@Valid @RequestBody RecuperacionRequest solicitud) {
		recuperacionService.solicitar(solicitud.correo());
	}

	@PostMapping("/restablecimientos")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@SecurityRequirements
	@Operation(summary = "Restablece la contraseña",
			description = "Usa el token del enlace, que sirve una sola vez. Cierra las sesiones del usuario.")
	@ApiResponse(responseCode = "204", description = "La contraseña fue cambiada")
	@ApiResponse(responseCode = "400", description = "El enlace o la contraseña no son válidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403", description = "Falta el token CSRF o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void restablecer(@Valid @RequestBody RestablecimientoRequest restablecimiento) {
		recuperacionService.restablecer(restablecimiento.token(), restablecimiento.contrasena());
	}

}
