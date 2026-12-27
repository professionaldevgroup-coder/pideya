package com.juanfedevmaster.app.pideya.tarifas.dto;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record CuponAplicadoDto(
		Long id,
		String codigo,
		TipoCupon tipo,
		@Schema(description = "Cero si el cupón no se puede usar. Nulo si es de envío gratis y no se conoce el envío",
				nullable = true)
		BigDecimal descuento,
		@Schema(description = "Por qué no se puede usar. Nulo si es válido", nullable = true)
		String motivoRechazo) {
}
