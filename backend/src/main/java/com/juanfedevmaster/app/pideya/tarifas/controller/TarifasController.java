package com.juanfedevmaster.app.pideya.tarifas.controller;

import com.juanfedevmaster.app.pideya.tarifas.dto.TarifasDto;
import com.juanfedevmaster.app.pideya.tarifas.service.ConfiguracionTarifasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administracion/tarifas/actual")
@Tag(name = "Tarifas de envío", description = "Solo para el administrador")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class TarifasController {

	private final ConfiguracionTarifasService configuracionTarifasService;

	public TarifasController(ConfiguracionTarifasService configuracionTarifasService) {
		this.configuracionTarifasService = configuracionTarifasService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta las tarifas", description = "Tarifas por distancia y cobertura máxima vigentes.")
	@ApiResponse(responseCode = "200", description = "Configuración vigente")
	public TarifasDto consultar() {
		return configuracionTarifasService.consultar();
	}

	@PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Guarda las tarifas", description = "Aplican desde la siguiente consulta de cobertura.")
	@ApiResponse(responseCode = "200", description = "La configuración fue guardada")
	@ApiResponse(responseCode = "400",
			description = "Hay datos inválidos, o la cobertura es menor que la distancia de la tarifa base",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public TarifasDto guardar(@Valid @RequestBody TarifasDto tarifas) {
		return configuracionTarifasService.guardar(tarifas);
	}

}
