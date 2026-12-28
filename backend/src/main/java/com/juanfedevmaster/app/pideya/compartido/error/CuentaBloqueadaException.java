package com.juanfedevmaster.app.pideya.compartido.error;

public class CuentaBloqueadaException extends RuntimeException {

	public CuentaBloqueadaException() {
		super("Tu cuenta está bloqueada. Comunícate con el administrador.");
	}

}
