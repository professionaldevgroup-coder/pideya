package com.juanfedevmaster.app.pideya.tarifas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** El cliente ya usó el cupón en un pedido. */
@Entity
@Table(name = "usos_cupon")
public class UsoCupon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long cuponId;

	private Long usuarioId;

	protected UsoCupon() {
	}

}
