package com.juanfedevmaster.app.pideya.direcciones.dto;

import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DireccionRequest(
		@Schema(example = "Casa")
		@NotNull(message = NOMBRE_INVALIDO)
		@Size(min = 1, max = 50, message = NOMBRE_INVALIDO)
		String nombre,

		@Schema(example = "Carrera 70 # 44-21, Medellín")
		@NotNull(message = DIRECCION_INVALIDA)
		@Size(min = 5, max = 200, message = DIRECCION_INVALIDA)
		String direccion,

		@Schema(description = "Opcional", example = "Torre 2, apartamento 301")
		@Size(max = 200, message = "Las indicaciones deben tener máximo 200 caracteres")
		String indicaciones,

		@Schema(description = "Punto que el cliente confirmó en el mapa. Vale más que el texto de la dirección")
		@NotNull(message = "Marca y confirma el punto en el mapa")
		@Valid
		PuntoDto punto) {

	static final String DIRECCION_INVALIDA = "Escribe una dirección de 5 a 200 caracteres";

	private static final String NOMBRE_INVALIDO = "Escribe un nombre de máximo 50 caracteres";

	public DireccionRequest {
		nombre = nombre == null ? null : nombre.strip();
		direccion = direccion == null ? null : direccion.strip();
		indicaciones = indicaciones == null || indicaciones.isBlank() ? null : indicaciones.strip();
	}

}
