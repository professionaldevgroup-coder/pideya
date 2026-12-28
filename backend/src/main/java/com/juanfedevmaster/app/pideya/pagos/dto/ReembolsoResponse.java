package com.juanfedevmaster.app.pideya.pagos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Se devuelve a la misma tarjeta del pago")
public record ReembolsoResponse(
		BigDecimal valor,
		String numeroAprobacion,
		@Schema(description = "Hora de Bogotá")
		LocalDateTime fecha) {
}
