package com.juanfedevmaster.app.pideya.restaurantes.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record PuntoDto(
		@NotNull(message = INVALIDO)
		@DecimalMin(value = "-90", message = INVALIDO)
		@DecimalMax(value = "90", message = INVALIDO)
		Double latitud,

		@NotNull(message = INVALIDO)
		@DecimalMin(value = "-180", message = INVALIDO)
		@DecimalMax(value = "180", message = INVALIDO)
		Double longitud) {

	private static final String INVALIDO = "Marca un punto válido en el mapa";

}
