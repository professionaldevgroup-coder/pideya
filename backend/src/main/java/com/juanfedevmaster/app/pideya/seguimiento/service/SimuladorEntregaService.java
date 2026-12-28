package com.juanfedevmaster.app.pideya.seguimiento.service;

import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

/** Solo calcula: recibe todo, incluida la hora actual, y no depende de nada más. */
@Service
public class SimuladorEntregaService {

	private static final BigDecimal MILISEGUNDOS_POR_HORA = BigDecimal.valueOf(Duration.ofHours(1).toMillis());

	/** Al cumplirse exacto el tiempo del recorrido, ya llegó. */
	public boolean llego(Instant salida, BigDecimal distanciaKm, BigDecimal velocidadKmh, Instant ahora) {
		return !ahora.isBefore(llegada(salida, distanciaKm, velocidadKmh));
	}

	/** Una fracción de segundo cuenta como un segundo: solo es 0 cuando ya llegó. */
	public long segundosRestantes(Instant salida, BigDecimal distanciaKm, BigDecimal velocidadKmh, Instant ahora) {
		Duration falta = Duration.between(ahora, llegada(salida, distanciaKm, velocidadKmh));
		return falta.isPositive() ? falta.plusSeconds(1).minusNanos(1).toSeconds() : 0;
	}

	/**
	 * La fracción del tiempo que ha pasado, aplicada al largo de la ruta. Nunca sale de ella: antes de la salida está
	 * en el primer punto y después de la llegada, en el último.
	 */
	public PosicionMoto posicion(List<Punto> ruta, Instant salida, BigDecimal distanciaKm, BigDecimal velocidadKmh,
			Instant ahora) {
		int ultimo = ruta.size() - 1;
		if (llego(salida, distanciaKm, velocidadKmh, ahora)) {
			return new PosicionMoto(ruta.get(ultimo), ultimo);
		}
		double transcurrido = Math.max(0, Duration.between(salida, ahora).toMillis());
		double fraccion = transcurrido / Duration.between(salida, llegada(salida, distanciaKm, velocidadKmh)).toMillis();
		double faltan = fraccion * largo(ruta);
		for (int i = 0; i < ultimo; i++) {
			double tramo = ruta.get(i).metrosEnLineaRectaHasta(ruta.get(i + 1));
			if (faltan < tramo) {
				return new PosicionMoto(entre(ruta.get(i), ruta.get(i + 1), faltan / tramo), i);
			}
			faltan -= tramo;
		}
		return new PosicionMoto(ruta.get(ultimo), ultimo);
	}

	private Instant llegada(Instant salida, BigDecimal distanciaKm, BigDecimal velocidadKmh) {
		return salida.plusMillis(distanciaKm.multiply(MILISEGUNDOS_POR_HORA)
				.divide(velocidadKmh, 0, RoundingMode.CEILING)
				.longValueExact());
	}

	private double largo(List<Punto> ruta) {
		double metros = 0;
		for (int i = 0; i < ruta.size() - 1; i++) {
			metros += ruta.get(i).metrosEnLineaRectaHasta(ruta.get(i + 1));
		}
		return metros;
	}

	private Punto entre(Punto desde, Punto hasta, double fraccion) {
		return new Punto(desde.latitud() + (hasta.latitud() - desde.latitud()) * fraccion,
				desde.longitud() + (hasta.longitud() - desde.longitud()) * fraccion);
	}

}
