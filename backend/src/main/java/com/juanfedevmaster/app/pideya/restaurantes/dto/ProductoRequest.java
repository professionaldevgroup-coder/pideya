package com.juanfedevmaster.app.pideya.restaurantes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
		@NotNull(message = "Elige la categoría")
		Long categoriaId,

		@NotBlank(message = "Escribe el nombre")
		@Size(max = 100, message = "El nombre debe tener máximo 100 caracteres")
		String nombre,

		@Size(max = 500, message = "La descripción debe tener máximo 500 caracteres")
		String descripcion,

		@Schema(description = "Pesos colombianos, sin decimales", example = "18000")
		@NotNull(message = PRECIO_INVALIDO)
		@DecimalMin(value = "1", message = PRECIO_INVALIDO)
		@DecimalMax(value = "10000000", message = PRECIO_INVALIDO)
		@Digits(integer = 8, fraction = 0, message = PRECIO_INVALIDO)
		BigDecimal precio) {

	private static final String PRECIO_INVALIDO = "Escribe un precio entero entre $1 y $10.000.000";

}
