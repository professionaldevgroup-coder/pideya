package com.juanfedevmaster.app.pideya.acceso.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RestablecimientoRequest(
		@NotBlank(message = "El enlace no es válido o ya venció. Solicita uno nuevo.")
		String token,

		@Schema(description = "Entre 8 y 72 caracteres")
		@NotNull(message = "La contraseña debe tener entre 8 y 72 caracteres")
		@Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
		String contrasena) {
}
