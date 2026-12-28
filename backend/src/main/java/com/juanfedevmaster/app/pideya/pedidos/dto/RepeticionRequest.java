package com.juanfedevmaster.app.pideya.pedidos.dto;

import jakarta.validation.constraints.NotNull;

public record RepeticionRequest(
		@NotNull(message = "Primero registra una dirección")
		Long direccionId,

		boolean reemplazar) {
}
