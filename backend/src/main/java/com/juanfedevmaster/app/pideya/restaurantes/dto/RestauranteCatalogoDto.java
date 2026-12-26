package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.restaurantes.domain.TipoComida;
import java.math.BigDecimal;

public record RestauranteCatalogoDto(Long id, String nombre, String descripcion, TipoComida tipoComida,
		BigDecimal pedidoMinimo, boolean abierto, PuntoDto punto) {
}
