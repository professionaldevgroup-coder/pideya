package com.juanfedevmaster.app.pideya.seguimiento.dto;

import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record InicioSeguimientoResponse(
		PuntoDto restaurante,
		PuntoDto destino,
		@Schema(description = "Puntos en orden, del restaurante al destino. Nula si no se pudo obtener", nullable = true)
		List<PuntoDto> ruta) {
}
