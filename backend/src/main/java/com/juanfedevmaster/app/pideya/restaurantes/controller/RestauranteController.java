package com.juanfedevmaster.app.pideya.restaurantes.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.restaurantes.dto.HorarioRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.MiRestauranteResponse;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurante")
@Tag(name = "Mi restaurante", description = "Datos y horario del restaurante con sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "La cuenta no tiene un restaurante",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class RestauranteController {

	private final RestauranteService restauranteService;

	public RestauranteController(RestauranteService restauranteService) {
		this.restauranteService = restauranteService;
	}

	@GetMapping(path = "/restaurantes/actual", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta mi restaurante",
			description = "Datos, horario, si está abierto ahora en hora de Bogotá y si admite pedidos.")
	@ApiResponse(responseCode = "200", description = "Datos del restaurante propio")
	public MiRestauranteResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return restauranteService.consultarPropio(usuario.getId());
	}

	@PutMapping(path = "/horarios", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Guarda el horario",
			description = "Reemplaza el horario de la semana. Si el cierre es menor que la apertura, cierra al día siguiente.")
	@ApiResponse(responseCode = "200", description = "El horario fue guardado")
	@ApiResponse(responseCode = "400", description = "Falta una hora, apertura y cierre son iguales o hay un día repetido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public MiRestauranteResponse guardarHorario(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody HorarioRequest horario) {
		return restauranteService.guardarHorario(usuario.getId(), horario);
	}

}
