package com.juanfedevmaster.app.pideya.carrito.dto;

import com.juanfedevmaster.app.pideya.carrito.domain.EstadoLinea;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record LineaCarritoResponse(
		Long id,
		@Schema(description = "Nulo si el restaurante eliminó el producto", nullable = true)
		Long productoId,
		String nombre,
		String nota,
		int cantidad,
		BigDecimal precio,
		@Schema(description = "Solo si el precio cambió y el cliente no lo ha aceptado", nullable = true)
		BigDecimal precioAnterior,
		BigDecimal valor,
		@Schema(description = "Solo las líneas disponibles suman al subtotal")
		EstadoLinea estado) {
}
