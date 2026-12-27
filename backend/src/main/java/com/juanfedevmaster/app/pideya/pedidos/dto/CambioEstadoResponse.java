package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record CambioEstadoResponse(
		EstadoPedido estado,
		@Schema(description = "Hora de Bogotá")
		LocalDateTime fecha) {
}
