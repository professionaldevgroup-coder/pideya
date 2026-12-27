package com.juanfedevmaster.app.pideya.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PedidoRequest(
		@NotNull(message = "Elige una dirección")
		Long direccionId,

		@Schema(description = "El total que el cliente vio en el resumen", example = "25500")
		@NotNull(message = "Falta el total del pedido")
		BigDecimal total) {
}
