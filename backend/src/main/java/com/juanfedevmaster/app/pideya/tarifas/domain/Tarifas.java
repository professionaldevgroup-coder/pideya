package com.juanfedevmaster.app.pideya.tarifas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Configuración única del sistema. La fila la crea la migración, con los valores iniciales. */
@Entity
@Table(name = "tarifas")
public class Tarifas {

	public static final int ID = 1;

	@Id
	private Integer id;

	private BigDecimal tarifaBase;

	private BigDecimal distanciaBaseKm;

	private BigDecimal tarifaAdicional;

	private BigDecimal coberturaMaximaKm;

	protected Tarifas() {
	}

	public void cambiar(BigDecimal tarifaBase, BigDecimal distanciaBaseKm, BigDecimal tarifaAdicional,
			BigDecimal coberturaMaximaKm) {
		this.tarifaBase = tarifaBase;
		this.distanciaBaseKm = distanciaBaseKm;
		this.tarifaAdicional = tarifaAdicional;
		this.coberturaMaximaKm = coberturaMaximaKm;
	}

	public BigDecimal getTarifaBase() {
		return tarifaBase;
	}

	public BigDecimal getDistanciaBaseKm() {
		return distanciaBaseKm;
	}

	public BigDecimal getTarifaAdicional() {
		return tarifaAdicional;
	}

	public BigDecimal getCoberturaMaximaKm() {
		return coberturaMaximaKm;
	}

}
