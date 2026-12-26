package com.juanfedevmaster.app.pideya.tarifas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TarifasDto(
		@Schema(description = "Pesos colombianos, sin decimales", example = "3000")
		@NotNull(message = TARIFA_INVALIDA)
		@DecimalMin(value = "0", message = TARIFA_INVALIDA)
		@DecimalMax(value = "1000000", message = TARIFA_INVALIDA)
		@Digits(integer = 7, fraction = 0, message = TARIFA_INVALIDA)
		BigDecimal tarifaBase,

		@Schema(description = "Distancia incluida en la tarifa base", example = "2")
		@NotNull(message = DISTANCIA_INVALIDA)
		@DecimalMin(value = "0.1", message = DISTANCIA_INVALIDA)
		@DecimalMax(value = "100", message = DISTANCIA_INVALIDA)
		@Digits(integer = 3, fraction = 1, message = DISTANCIA_INVALIDA)
		BigDecimal distanciaBaseKm,

		@Schema(description = "Por cada km adicional o fracción, en pesos colombianos sin decimales", example = "1000")
		@NotNull(message = TARIFA_INVALIDA)
		@DecimalMin(value = "0", message = TARIFA_INVALIDA)
		@DecimalMax(value = "1000000", message = TARIFA_INVALIDA)
		@Digits(integer = 7, fraction = 0, message = TARIFA_INVALIDA)
		BigDecimal tarifaAdicional,

		@Schema(description = "Distancia de ruta máxima, inclusive", example = "8")
		@NotNull(message = DISTANCIA_INVALIDA)
		@DecimalMin(value = "0.1", message = DISTANCIA_INVALIDA)
		@DecimalMax(value = "100", message = DISTANCIA_INVALIDA)
		@Digits(integer = 3, fraction = 1, message = DISTANCIA_INVALIDA)
		BigDecimal coberturaMaximaKm) {

	private static final String TARIFA_INVALIDA = "Escribe un valor entero entre $0 y $1.000.000";

	private static final String DISTANCIA_INVALIDA = "Escribe una distancia entre 0,1 y 100 km, con máximo un decimal";

}
