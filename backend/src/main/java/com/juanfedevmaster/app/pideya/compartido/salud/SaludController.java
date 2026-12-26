package com.juanfedevmaster.app.pideya.compartido.salud;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/salud")
@Tag(name = "Salud", description = "Estado del sistema")
public class SaludController {

	private final SaludService saludService;

	public SaludController(SaludService saludService) {
		this.saludService = saludService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirements
	@Operation(summary = "Consulta el estado del sistema",
			description = "Confirma que el backend responde y que puede consultar la base de datos. No requiere sesión.")
	@ApiResponse(responseCode = "200", description = "La base de datos está conectada")
	@ApiResponse(responseCode = "503", description = "La base de datos no está disponible",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public SaludResponse consultar() {
		if (!saludService.baseDeDatosConectada()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "La base de datos no está disponible");
		}
		return new SaludResponse(true);
	}

}
