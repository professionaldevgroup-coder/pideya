package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.compartido.config.EntregaProperties;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import org.springframework.stereotype.Service;

/** Solo calcula: no accede a la base de datos ni a servicios externos. */
@Service
public class TiempoEntregaService {

	private final Duration preparacion;

	private final BigDecimal velocidadKmh;

	public TiempoEntregaService(EntregaProperties entrega) {
		this.preparacion = entrega.preparacion();
		this.velocidadKmh = entrega.velocidadKmh();
	}

	/** Preparación más recorrido. Una fracción de minuto cuenta como un minuto. */
	public int calcularMinutos(BigDecimal distanciaKm) {
		// Una sola división, al final, para no redondear dos veces
		BigDecimal segundosPorVelocidad = velocidadKmh.multiply(BigDecimal.valueOf(preparacion.toSeconds()))
				.add(distanciaKm.multiply(BigDecimal.valueOf(3600)));
		return segundosPorVelocidad.divide(velocidadKmh.multiply(BigDecimal.valueOf(60)), 0, RoundingMode.CEILING)
				.intValueExact();
	}

}
