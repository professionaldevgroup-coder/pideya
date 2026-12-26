package com.juanfedevmaster.app.pideya.acceso.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecuperacionRequest(
		@Schema(example = "cliente1@pideya.local")
		@NotBlank(message = "Escribe un correo válido")
		@Email(message = "Escribe un correo válido")
		@Size(max = 254, message = "Escribe un correo válido")
		String correo) {
}
