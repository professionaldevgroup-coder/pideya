package com.juanfedevmaster.app.pideya.compartido.salud;

import io.swagger.v3.oas.annotations.media.Schema;

public record SaludResponse(
		@Schema(description = "Indica si el backend pudo consultar la base de datos", example = "true")
		boolean baseDeDatosConectada) {
}
