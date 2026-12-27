package com.juanfedevmaster.app.pideya.compartido.error;

/** El mensaje se le muestra al usuario. */
public class PagoRechazadoException extends RuntimeException {

	public PagoRechazadoException(String mensaje) {
		super(mensaje);
	}

}
