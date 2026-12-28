package com.juanfedevmaster.app.pideya.pedidos.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** El tiempo que tiene el restaurante para responder, contado desde el pago. Al cumplirse exacto, ya venció. */
@Service
public class PlazoRespuestaService {

	private final Duration plazo;

	private final Clock reloj;

	public PlazoRespuestaService(@Value("${pideya.pedidos.tiempo-respuesta}") Duration plazo, Clock reloj) {
		this.plazo = plazo;
		this.reloj = reloj;
	}

	public boolean vencio(Instant pagadoEn) {
		return !pagadoEn.isAfter(ultimoPagoVencido());
	}

	/** Los pedidos pagados en este instante o antes ya vencieron. */
	public Instant ultimoPagoVencido() {
		return reloj.instant().minus(plazo);
	}

	/** Nunca es negativo. */
	public long segundosRestantes(Instant pagadoEn) {
		return Math.max(0, Duration.between(ultimoPagoVencido(), pagadoEn).toSeconds());
	}

}
