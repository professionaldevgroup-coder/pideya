package com.juanfedevmaster.app.pideya.tarifas.dto;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

public record CuponRequest(
		@Schema(description = "No distingue mayúsculas ni espacios en los extremos", example = "PIDEYA10")
		@NotNull(message = CODIGO_INVALIDO)
		@Pattern(regexp = "[A-Z0-9]{3,20}", message = CODIGO_INVALIDO)
		String codigo,

		@NotNull(message = "Elige el tipo de cupón")
		TipoCupon tipo,

		@Schema(description = "Porcentaje de 1 a 100, o pesos de 1 a 1.000.000. Se ignora en el envío gratis",
				example = "10", nullable = true)
		BigDecimal valor,

		@Schema(description = "Se compara con el subtotal, sin envío", example = "20000")
		@NotNull(message = COMPRA_INVALIDA)
		@DecimalMin(value = "0", message = COMPRA_INVALIDA)
		@DecimalMax(value = "1000000", message = COMPRA_INVALIDA)
		@Digits(integer = 7, fraction = 0, message = COMPRA_INVALIDA)
		BigDecimal compraMinima,

		@Schema(description = "Hora de Bogotá, incluida", example = "2026-12-27T08:00:00")
		@NotNull(message = "Elige la fecha y la hora de inicio")
		LocalDateTime inicio,

		@Schema(description = "Hora de Bogotá, no incluida", example = "2027-01-31T00:00:00")
		@NotNull(message = "Elige la fecha y la hora de fin")
		LocalDateTime fin,

		@Schema(example = "100")
		@NotNull(message = LIMITE_INVALIDO)
		@DecimalMin(value = "1", message = LIMITE_INVALIDO)
		@DecimalMax(value = "1000000", message = LIMITE_INVALIDO)
		@Digits(integer = 7, fraction = 0, message = LIMITE_INVALIDO)
		BigDecimal limiteUsos) {

	private static final String CODIGO_INVALIDO = "El código debe tener entre 3 y 20 letras o números, sin tildes ni espacios";

	private static final String COMPRA_INVALIDA = "Escribe un valor entero entre $0 y $1.000.000";

	private static final String LIMITE_INVALIDO = "Escribe un número entero entre 1 y 1.000.000";

	public CuponRequest {
		codigo = codigo == null ? null : codigo.strip().toUpperCase(Locale.ROOT);
	}

}
