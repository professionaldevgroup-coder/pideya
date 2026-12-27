package com.juanfedevmaster.app.pideya.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AplicarCuponRequest(
		@Schema(description = "No distingue mayúsculas ni espacios en los extremos", example = "PIDEYA10")
		@NotBlank(message = "Escribe el código del cupón")
		String codigo) {

	public AplicarCuponRequest {
		codigo = codigo == null ? null : codigo.strip();
	}

}
