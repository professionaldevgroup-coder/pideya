package com.juanfedevmaster.app.pideya.direcciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UbicacionRequest(
		@Schema(example = "Carrera 70 # 44-21, Medellín")
		@NotNull(message = DireccionRequest.DIRECCION_INVALIDA)
		@Size(min = 5, max = 200, message = DireccionRequest.DIRECCION_INVALIDA)
		String texto) {

	public UbicacionRequest {
		texto = texto == null ? null : texto.strip();
	}

}
