package com.juanfedevmaster.app.pideya.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AceptacionPrecioRequest(
		@Schema(description = "El precio nuevo que se le mostró al cliente", example = "19000")
		@NotNull(message = "Falta el precio que aceptas")
		BigDecimal precio) {
}
