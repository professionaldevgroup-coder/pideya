package com.juanfedevmaster.app.pideya.restaurantes.dto;

import java.math.BigDecimal;

public record ProductoCarritoDto(Long id, Long restauranteId, String nombre, BigDecimal precio, boolean disponible) {
}
