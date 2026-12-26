package com.juanfedevmaster.app.pideya.acceso.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record InicioSesionRequest(
		@Schema(example = "cliente1@pideya.local")
		@NotBlank(message = "Escribe tu correo")
		String correo,

		@NotBlank(message = "Escribe tu contraseña")
		String contrasena) {
}
