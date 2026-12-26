package com.juanfedevmaster.app.pideya.acceso.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
		@Schema(example = "Ana Pérez")
		@NotBlank(message = "Escribe tu nombre")
		@Size(max = 100, message = "El nombre debe tener máximo 100 caracteres")
		String nombre,

		@Schema(example = "ana@ejemplo.com")
		@NotBlank(message = CORREO_INVALIDO)
		@Email(message = CORREO_INVALIDO)
		@Size(max = 254, message = CORREO_INVALIDO)
		String correo,

		@Schema(description = "Entre 8 y 72 caracteres")
		@NotNull(message = CONTRASENA_INVALIDA)
		@Size(min = 8, max = 72, message = CONTRASENA_INVALIDA)
		String contrasena) {

	private static final String CORREO_INVALIDO = "Escribe un correo válido";

	private static final String CONTRASENA_INVALIDA = "La contraseña debe tener entre 8 y 72 caracteres";

}
