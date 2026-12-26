package com.juanfedevmaster.app.pideya.direcciones.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public record Punto(double latitud, double longitud) {

	private static final double RADIO_TIERRA_METROS = 6_371_000;

	/** Fórmula de haversine. */
	public double metrosEnLineaRectaHasta(Punto otro) {
		double senoLatitud = Math.sin(Math.toRadians(otro.latitud - latitud) / 2);
		double senoLongitud = Math.sin(Math.toRadians(otro.longitud - longitud) / 2);
		double a = senoLatitud * senoLatitud
				+ Math.cos(Math.toRadians(latitud)) * Math.cos(Math.toRadians(otro.latitud))
						* senoLongitud * senoLongitud;
		return 2 * RADIO_TIERRA_METROS * Math.asin(Math.min(1, Math.sqrt(a)));
	}

}
