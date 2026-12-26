package com.juanfedevmaster.app.pideya.restaurantes.dto;

import java.math.BigDecimal;

public record ProductoResponse(Long id, Long categoriaId, String nombre, String descripcion, BigDecimal precio,
		boolean disponible) {
}
