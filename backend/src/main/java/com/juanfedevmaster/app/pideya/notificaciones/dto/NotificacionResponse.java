package com.juanfedevmaster.app.pideya.notificaciones.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record NotificacionResponse(
		Long id,
		Long pedidoId,
		@Schema(description = "Estado al que pasó el pedido")
		EstadoPedido estado,
		String mensaje,
		@Schema(description = "Hora de Bogotá")
		LocalDateTime fecha,
		boolean leida) {
}
