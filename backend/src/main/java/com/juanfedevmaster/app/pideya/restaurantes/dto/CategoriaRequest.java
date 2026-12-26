package com.juanfedevmaster.app.pideya.restaurantes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
		@NotBlank(message = "Escribe el nombre de la categoría")
		@Size(max = 60, message = "El nombre debe tener máximo 60 caracteres")
		String nombre) {
}
