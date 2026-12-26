package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.restaurantes.domain.EstadoRestaurante;
import com.juanfedevmaster.app.pideya.restaurantes.domain.TipoComida;
import java.math.BigDecimal;

public record RestauranteResponse(Long id, String nombre, String descripcion, TipoComida tipoComida, String telefono,
		String direccion, BigDecimal pedidoMinimo, PuntoDto punto, EstadoRestaurante estado, String correo) {
}
