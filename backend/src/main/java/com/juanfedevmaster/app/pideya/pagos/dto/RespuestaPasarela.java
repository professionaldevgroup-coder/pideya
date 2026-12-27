package com.juanfedevmaster.app.pideya.pagos.dto;

/** Trae el número de aprobación si se aprobó, o el motivo si se rechazó. */
public record RespuestaPasarela(boolean aprobado, String numeroAprobacion, String motivo) {

	public static RespuestaPasarela aprobada(String numeroAprobacion) {
		return new RespuestaPasarela(true, numeroAprobacion, null);
	}

	public static RespuestaPasarela rechazada(String motivo) {
		return new RespuestaPasarela(false, null, motivo);
	}

}
