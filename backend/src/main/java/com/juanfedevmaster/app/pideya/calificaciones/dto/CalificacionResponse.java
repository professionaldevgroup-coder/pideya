package com.juanfedevmaster.app.pideya.calificaciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Sin datos de quién la escribió ni del pedido")
public record CalificacionResponse(
		int puntaje,
		@Schema(nullable = true)
		String comentario,
		@Schema(description = "Día en Bogotá, sin hora")
		LocalDate fecha) {
}
