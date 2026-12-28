package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Sin datos personales del cliente")
public record PedidoRestauranteResponse(
		Long id,
		EstadoPedido estado,
		@Schema(description = "Hora de Bogotá")
		LocalDateTime pagadoEn,
		@Schema(description = "Para aceptar o rechazar. Nulo si ya no espera respuesta", nullable = true)
		Long segundosRestantes,
		List<LineaPedidoResponse> lineas,
		BigDecimal total,
		@Schema(description = "Nulo si no se canceló", nullable = true)
		CancelacionResponse cancelacion,
		@Schema(description = "Las que se pueden hacer en este momento")
		List<AccionRestaurante> acciones) {
}
