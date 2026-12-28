package com.juanfedevmaster.app.pideya.administracion.controller;

import com.juanfedevmaster.app.pideya.administracion.dto.ReporteResponse;
import com.juanfedevmaster.app.pideya.administracion.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administracion/reportes")
@Tag(name = "Reportes", description = "Solo para el administrador")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
		schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
		schema = @Schema(implementation = ProblemDetail.class)))
public class ReporteController {

	private final ReporteService reporteService;

	public ReporteController(ReporteService reporteService) {
		this.reporteService = reporteService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Pedidos, ventas y cancelaciones por restaurante",
			description = "Cada pedido cuenta el día en que se pagó, en hora de Bogotá. Sin fechas, los últimos "
					+ "30 días.")
	@ApiResponse(responseCode = "200", description = "Una fila por restaurante y los totales")
	@ApiResponse(responseCode = "400", description = "Falta una fecha, no es válida o la inicial es posterior",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ReporteResponse consultar(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(required = false) Long restauranteId) {
		return reporteService.consultar(desde, hasta, restauranteId);
	}

}
