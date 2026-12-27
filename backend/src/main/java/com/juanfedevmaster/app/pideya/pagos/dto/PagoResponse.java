package com.juanfedevmaster.app.pideya.pagos.dto;

import com.juanfedevmaster.app.pideya.pagos.domain.ResultadoPago;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
		ResultadoPago resultado,
		@Schema(description = "Nulo si se aprobó", nullable = true)
		String motivo,
		BigDecimal valor,
		@Schema(example = "4242")
		String ultimosDigitos,
		@Schema(description = "Nulo si no se aprobó", nullable = true)
		String numeroAprobacion,
		@Schema(description = "Hora de Bogotá")
		LocalDateTime fecha) {
}
