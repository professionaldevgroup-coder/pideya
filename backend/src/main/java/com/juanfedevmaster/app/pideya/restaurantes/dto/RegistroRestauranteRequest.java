package com.juanfedevmaster.app.pideya.restaurantes.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegistroRestauranteRequest(
		@NotNull @Valid DatosRestauranteRequest datos,
		@NotNull @Valid CuentaRestauranteRequest cuenta) {
}
