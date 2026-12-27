package com.juanfedevmaster.app.pideya.pagos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** Un intento de pago que llegó a la pasarela. */
@Entity
@Table(name = "pagos")
public class Pago {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long pedidoId;

	private BigDecimal valor;

	@Enumerated(EnumType.STRING)
	private ResultadoPago resultado;

	/** Nulo si se aprobó. */
	private String motivo;

	private String ultimosDigitos;

	/** Nulo si no se aprobó. */
	private String numeroAprobacion;

	private Instant fecha;

	protected Pago() {
	}

	public Pago(Long pedidoId, BigDecimal valor, String ultimosDigitos, Instant fecha) {
		this.pedidoId = pedidoId;
		this.valor = valor;
		this.ultimosDigitos = ultimosDigitos;
		this.fecha = fecha;
	}

	public void aprobar(String numeroAprobacion) {
		resultado = ResultadoPago.APROBADO;
		this.numeroAprobacion = numeroAprobacion;
	}

	public void rechazar(String motivo) {
		resultado = ResultadoPago.RECHAZADO;
		this.motivo = motivo;
	}

	public void marcarSinRespuesta(String motivo) {
		resultado = ResultadoPago.SIN_RESPUESTA;
		this.motivo = motivo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public ResultadoPago getResultado() {
		return resultado;
	}

	public String getMotivo() {
		return motivo;
	}

	public String getUltimosDigitos() {
		return ultimosDigitos;
	}

	public String getNumeroAprobacion() {
		return numeroAprobacion;
	}

	public Instant getFecha() {
		return fecha;
	}

}
