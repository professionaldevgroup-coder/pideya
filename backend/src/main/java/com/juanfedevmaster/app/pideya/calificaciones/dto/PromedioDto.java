package com.juanfedevmaster.app.pideya.calificaciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record PromedioDto(
		@Schema(description = "Con un decimal, la mitad hacia arriba. Nulo sin calificaciones", nullable = true)
		BigDecimal promedio,
		long cantidad,
		long conComentario) {
}
