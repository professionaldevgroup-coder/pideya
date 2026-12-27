package com.juanfedevmaster.app.pideya.pedidos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "cambios_estado_pedido")
public class CambioEstado {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	private EstadoPedido estado;

	private Instant fecha;

	protected CambioEstado() {
	}

	CambioEstado(EstadoPedido estado, Instant fecha) {
		this.estado = estado;
		this.fecha = fecha;
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public Instant getFecha() {
		return fecha;
	}

}
