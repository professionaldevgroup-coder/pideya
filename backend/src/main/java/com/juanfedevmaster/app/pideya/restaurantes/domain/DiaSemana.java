package com.juanfedevmaster.app.pideya.restaurantes.domain;

import java.time.DayOfWeek;

public enum DiaSemana {
	LUNES,
	MARTES,
	MIERCOLES,
	JUEVES,
	VIERNES,
	SABADO,
	DOMINGO;

	public static DiaSemana de(DayOfWeek dia) {
		return values()[dia.getValue() - 1];
	}

	public DiaSemana anterior() {
		return values()[(ordinal() + 6) % 7];
	}

}
