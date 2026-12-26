package com.juanfedevmaster.app.pideya.compartido.error;

/** Falló un servicio externo. El mensaje se le muestra al usuario. */
public class ServicioNoDisponibleException extends RuntimeException {

	public ServicioNoDisponibleException(String mensaje) {
		super(mensaje);
	}

}
