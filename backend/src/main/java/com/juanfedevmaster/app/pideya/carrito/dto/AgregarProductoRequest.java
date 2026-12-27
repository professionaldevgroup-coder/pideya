package com.juanfedevmaster.app.pideya.carrito.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AgregarProductoRequest(
		@NotNull(message = "Elige un producto")
		Long productoId,

		@NotNull(message = LineaRequest.CANTIDAD_INVALIDA)
		@DecimalMin(value = "1", message = LineaRequest.CANTIDAD_INVALIDA)
		@DecimalMax(value = "50", message = LineaRequest.CANTIDAD_INVALIDA)
		@Digits(integer = 2, fraction = 0, message = LineaRequest.CANTIDAD_INVALIDA)
		BigDecimal cantidad,

		@Size(max = 200, message = LineaRequest.NOTA_LARGA)
		String nota,

		@NotNull(message = "Primero registra una dirección")
		Long direccionId,

		boolean vaciar) {

	public AgregarProductoRequest {
		nota = nota == null ? "" : nota.strip();
	}

}
