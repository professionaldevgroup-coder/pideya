package com.juanfedevmaster.app.pideya.tarifas.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoCuponRequest(
		@NotNull(message = "Indica si el cupón queda activo")
		Boolean activo) {
}
