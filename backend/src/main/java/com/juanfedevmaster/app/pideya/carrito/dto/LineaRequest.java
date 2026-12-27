package com.juanfedevmaster.app.pideya.carrito.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LineaRequest(
		@NotNull(message = CANTIDAD_INVALIDA)
		@DecimalMin(value = "1", message = CANTIDAD_INVALIDA)
		@DecimalMax(value = "50", message = CANTIDAD_INVALIDA)
		@Digits(integer = 2, fraction = 0, message = CANTIDAD_INVALIDA)
		BigDecimal cantidad,

		@Size(max = 200, message = NOTA_LARGA)
		String nota) {

	static final String CANTIDAD_INVALIDA = "La cantidad debe ser un número entero entre 1 y 50";

	static final String NOTA_LARGA = "La nota debe tener máximo 200 caracteres";

	public LineaRequest {
		nota = nota == null ? "" : nota.strip();
	}

}
