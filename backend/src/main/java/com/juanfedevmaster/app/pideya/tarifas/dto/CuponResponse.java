package com.juanfedevmaster.app.pideya.tarifas.dto;

import com.juanfedevmaster.app.pideya.tarifas.domain.EstadoCupon;
import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CuponResponse(
		Long id,
		String codigo,
		TipoCupon tipo,
		@Schema(description = "Porcentaje o pesos, según el tipo. Nulo en el envío gratis", nullable = true)
		BigDecimal valor,
		BigDecimal compraMinima,
		@Schema(description = "Hora de Bogotá, incluida")
		LocalDateTime inicio,
		@Schema(description = "Hora de Bogotá, no incluida")
		LocalDateTime fin,
		int limiteUsos,
		int usos,
		boolean activo,
		EstadoCupon estado) {
}
