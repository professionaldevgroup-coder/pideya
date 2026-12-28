package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CancelacionRequest(
		@Schema(description = "El estado que el cliente vio. Si ya cambió, no se cancela", example = "PAGADO")
		@NotNull(message = "Falta el estado del pedido")
		EstadoPedido estado) {
}
