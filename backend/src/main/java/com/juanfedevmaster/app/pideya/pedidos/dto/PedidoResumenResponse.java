package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResumenResponse(
		Long id,
		EstadoPedido estado,
		String restauranteNombre,
		@Schema(description = "Cuándo se creó, en hora de Bogotá")
		LocalDateTime fecha,
		BigDecimal total) {
}
