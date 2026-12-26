package com.juanfedevmaster.app.pideya.restaurantes.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categorias")
public class Categoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long restauranteId;

	private String nombre;

	protected Categoria() {
	}

	public Categoria(Long restauranteId, String nombre) {
		this.restauranteId = restauranteId;
		this.nombre = nombre;
	}

	public void cambiarNombre(String nombre) {
		this.nombre = nombre;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

}
