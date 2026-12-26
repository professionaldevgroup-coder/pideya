package com.juanfedevmaster.app.pideya.direcciones.dto;

import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;

public record DireccionResponse(Long id, String nombre, String direccion, String indicaciones, PuntoDto punto,
		boolean principal) {
}
