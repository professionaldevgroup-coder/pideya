package com.juanfedevmaster.app.pideya.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RechazoRequest(
		@Schema(description = "El cliente lo ve", example = "Se nos acabó un ingrediente")
		@NotNull(message = MOTIVO_INVALIDO)
		@Size(min = 1, max = 200, message = MOTIVO_INVALIDO)
		String motivo) {

	private static final String MOTIVO_INVALIDO = "Escribe el motivo, de máximo 200 caracteres";

	public RechazoRequest {
		motivo = motivo == null ? null : motivo.strip();
	}

}
