package com.juanfedevmaster.app.pideya.tarifas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "cupones")
public class Cupon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String codigo;

	@Enumerated(EnumType.STRING)
	private TipoCupon tipo;

	/** Porcentaje o pesos, según el tipo. Nulo en el envío gratis. */
	private BigDecimal valor;

	private BigDecimal compraMinima;

	private Instant inicio;

	private Instant fin;

	private int limiteUsos;

	private boolean activo = true;

	@Formula("(SELECT count(*) FROM usos_cupon u WHERE u.cupon_id = id)")
	private int usos;

	public void cambiarDatos(String codigo, TipoCupon tipo, BigDecimal valor, BigDecimal compraMinima, Instant inicio,
			Instant fin, int limiteUsos) {
		this.codigo = codigo;
		this.tipo = tipo;
		this.valor = valor;
		this.compraMinima = compraMinima;
		this.inicio = inicio;
		this.fin = fin;
		this.limiteUsos = limiteUsos;
	}

	public void cambiarActivo(boolean activo) {
		this.activo = activo;
	}

	/** El instante de inicio está incluido y el de fin no. */
	public EstadoCupon estado(Instant ahora) {
		if (!activo) {
			return EstadoCupon.INACTIVO;
		}
		if (!ahora.isBefore(fin)) {
			return EstadoCupon.VENCIDO;
		}
		if (usos >= limiteUsos) {
			return EstadoCupon.AGOTADO;
		}
		return ahora.isBefore(inicio) ? EstadoCupon.PROGRAMADO : EstadoCupon.VIGENTE;
	}

	public Long getId() {
		return id;
	}

	public String getCodigo() {
		return codigo;
	}

	public TipoCupon getTipo() {
		return tipo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public BigDecimal getCompraMinima() {
		return compraMinima;
	}

	public Instant getInicio() {
		return inicio;
	}

	public Instant getFin() {
		return fin;
	}

	public int getLimiteUsos() {
		return limiteUsos;
	}

	public boolean isActivo() {
		return activo;
	}

	public int getUsos() {
		return usos;
	}

}
