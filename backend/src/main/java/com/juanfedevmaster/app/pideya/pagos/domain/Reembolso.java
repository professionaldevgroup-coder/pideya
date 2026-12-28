package com.juanfedevmaster.app.pideya.pagos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** Devuelve el pago aprobado de un pedido. La base admite uno solo por pedido. */
@Entity
@Table(name = "reembolsos")
public class Reembolso {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long pedidoId;

	private BigDecimal valor;

	private String numeroAprobacion;

	private Instant fecha;

	protected Reembolso() {
	}

	public Reembolso(Long pedidoId, BigDecimal valor, String numeroAprobacion, Instant fecha) {
		this.pedidoId = pedidoId;
		this.valor = valor;
		this.numeroAprobacion = numeroAprobacion;
		this.fecha = fecha;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public String getNumeroAprobacion() {
		return numeroAprobacion;
	}

	public Instant getFecha() {
		return fecha;
	}

}
