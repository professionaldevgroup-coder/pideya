package com.juanfedevmaster.app.pideya.pagos.dto;

/** Vive solo en memoria mientras se cobra. */
public record TarjetaDto(String numero, String titular, String vencimiento, String codigo) {

	public String ultimosDigitos() {
		return numero.substring(numero.length() - 4);
	}

	/** Sin número ni código, para que nunca lleguen a un log. */
	@Override
	public String toString() {
		return "TarjetaDto[ultimosDigitos=" + ultimosDigitos() + "]";
	}

}
