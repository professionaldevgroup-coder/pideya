package com.juanfedevmaster.app.pideya.direcciones.dto;

import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record CoberturaResponse(
		Long restauranteId,

		String restaurante,

		@Schema(description = "SIN_VERIFICAR significa que openrouteservice falló, no que el restaurante no llegue")
		EstadoCobertura estado,

		@Schema(description = "Distancia de la ruta. Nula si no se conoce")
		BigDecimal distanciaKm,

		@Schema(description = "Pesos colombianos. Solo si hay cobertura")
		BigDecimal costoEnvio) {
}
