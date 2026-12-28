package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.ResponsableCancelacion;
import io.swagger.v3.oas.annotations.media.Schema;

public record CancelacionResponse(
		@Schema(description = "SISTEMA si el restaurante no respondió a tiempo")
		ResponsableCancelacion responsable,
		@Schema(description = "Solo cuando rechaza el restaurante", nullable = true)
		String motivo) {
}
