package com.juanfedevmaster.app.pideya.calificaciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** El puntaje es decimal para rechazar 4.5: como entero, llegaría convertido en 4. */
public record CalificacionRequest(
		@Schema(description = "Entero de 1 a 5")
		@NotNull(message = PUNTAJE_INVALIDO)
		@Digits(integer = 1, fraction = 0, message = PUNTAJE_INVALIDO)
		@DecimalMin(value = "1", message = PUNTAJE_INVALIDO)
		@DecimalMax(value = "5", message = PUNTAJE_INVALIDO)
		BigDecimal puntaje,

		@Schema(nullable = true)
		@Size(max = 300, message = "El comentario admite máximo 300 caracteres")
		String comentario) {

	private static final String PUNTAJE_INVALIDO = "Elige un puntaje entero de 1 a 5";

	public CalificacionRequest {
		comentario = comentario == null || comentario.isBlank() ? null : comentario.strip();
	}

}
