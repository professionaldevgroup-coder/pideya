package com.juanfedevmaster.app.pideya.tarifas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** El cliente ya usó el cupón en un pedido. Para devolver el cupón, se elimina. */
@Entity
@Table(name = "usos_cupon")
public class UsoCupon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long cuponId;

	private Long usuarioId;

	/** Nulo solo en los usos de ejemplo. */
	private Long pedidoId;

	protected UsoCupon() {
	}

	public UsoCupon(Long cuponId, Long usuarioId, Long pedidoId) {
		this.cuponId = cuponId;
		this.usuarioId = usuarioId;
		this.pedidoId = pedidoId;
	}

}
