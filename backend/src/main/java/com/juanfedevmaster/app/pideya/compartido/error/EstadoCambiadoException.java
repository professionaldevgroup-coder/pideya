package com.juanfedevmaster.app.pideya.compartido.error;

/** La acción no se puede hacer en el estado actual. El mensaje se le muestra al usuario. */
public class EstadoCambiadoException extends RuntimeException {

	private final String estadoActual;

	public EstadoCambiadoException(String mensaje, String estadoActual) {
		super(mensaje);
		this.estadoActual = estadoActual;
	}

	public String getEstadoActual() {
		return estadoActual;
	}

}
