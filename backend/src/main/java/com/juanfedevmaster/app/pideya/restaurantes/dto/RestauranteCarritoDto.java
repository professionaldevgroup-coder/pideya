package com.juanfedevmaster.app.pideya.restaurantes.dto;

import java.math.BigDecimal;

/** El punto es nulo solo en un restaurante que nunca se ha activado. */
public record RestauranteCarritoDto(Long id, String nombre, BigDecimal pedidoMinimo, boolean abierto, boolean activo,
		PuntoDto punto) {
}
