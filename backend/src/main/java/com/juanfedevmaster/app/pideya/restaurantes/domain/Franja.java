package com.juanfedevmaster.app.pideya.restaurantes.domain;

import jakarta.persistence.Embeddable;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Horario de un día. Si el cierre es menor que la apertura, termina al día siguiente. */
@Embeddable
public record Franja(
		// Sin esto, hibernate.jdbc.time_zone=UTC desplaza estas horas, que son locales de Bogotá
		@JdbcTypeCode(SqlTypes.LOCAL_TIME) LocalTime apertura,
		@JdbcTypeCode(SqlTypes.LOCAL_TIME) LocalTime cierre) {

	public boolean cruzaMedianoche() {
		return cierre.isBefore(apertura);
	}

	/** La apertura está incluida y el cierre no. */
	public boolean cubreElMismoDia(LocalTime hora) {
		return !hora.isBefore(apertura) && (cruzaMedianoche() || hora.isBefore(cierre));
	}

	public boolean cubreElDiaSiguiente(LocalTime hora) {
		return cruzaMedianoche() && hora.isBefore(cierre);
	}

}
