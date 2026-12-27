package com.juanfedevmaster.app.pideya.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
		@Schema(description = "Nulo si el carrito está vacío", nullable = true)
		Long restauranteId,
		@Schema(nullable = true)
		String restauranteNombre,
		boolean abierto,
		List<LineaCarritoResponse> lineas,
		BigDecimal subtotal,
		@Schema(nullable = true)
		BigDecimal pedidoMinimo,
		@Schema(description = "Cuánto falta para el pedido mínimo")
		BigDecimal faltante,
		boolean cumpleMinimo) {

	public static CarritoResponse vacio() {
		return new CarritoResponse(null, null, false, List.of(), BigDecimal.ZERO, null, BigDecimal.ZERO, false);
	}

}
