package com.juanfedevmaster.app.pideya.pagos.domain;

public enum ResultadoPago {
	APROBADO,
	RECHAZADO,
	/** La pasarela no respondió: no hubo cobro. */
	SIN_RESPUESTA
}
