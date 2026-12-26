package com.juanfedevmaster.app.pideya.acceso.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
		@Schema(example = "Ana Pérez")
		@NotBlank(message = "Escribe tu nombre")
		@Size(max = 100, message = "El nombre debe tener máximo 100 caracteres")
		String nombre) {
}
