package com.juanfedevmaster.app.pideya.compartido.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Duration;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Un valor inválido impide arrancar, y el error dice cuál es. */
@Validated
@ConfigurationProperties("pideya.entrega")
public record EntregaProperties(
		@NotNull Duration preparacion,
		@NotNull @Positive BigDecimal velocidadKmh,
		@NotNull @Positive BigDecimal aceleracion,
		// El navegador da por cortada la conexión después de 10 segundos sin recibir nada
		@NotNull @DurationMin(seconds = 1) @DurationMax(seconds = 5) Duration envioPosicion) {

	/** La de la moto en el mapa. El tiempo estimado del resumen usa la velocidad sin acelerar. */
	public BigDecimal velocidadSimuladaKmh() {
		return velocidadKmh.multiply(aceleracion);
	}

}
