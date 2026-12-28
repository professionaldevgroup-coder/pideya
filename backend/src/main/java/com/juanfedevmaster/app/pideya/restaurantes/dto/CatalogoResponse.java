package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.calificaciones.dto.PromedioDto;
import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.restaurantes.domain.TipoComida;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record CatalogoResponse(
		Long id,

		String nombre,

		String descripcion,

		TipoComida tipoComida,

		BigDecimal pedidoMinimo,

		@Schema(description = "Según su horario y la hora de Bogotá")
		boolean abierto,

		@Schema(description = "Nulo si el menú se consulta sin dirección")
		EstadoCobertura estadoCobertura,

		@Schema(description = "Distancia de la ruta. Nula si no se conoce")
		BigDecimal distanciaKm,

		@Schema(description = "Pesos colombianos. Solo si hay cobertura")
		BigDecimal costoEnvio,

		PromedioDto resumen) {
}
