package com.juanfedevmaster.app.pideya.restaurantes.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long restauranteId;

	private Long categoriaId;

	private String nombre;

	private String descripcion;

	private BigDecimal precio;

	private boolean disponible = true;

	protected Producto() {
	}

	public Producto(Long restauranteId) {
		this.restauranteId = restauranteId;
	}

	public void cambiarDatos(Long categoriaId, String nombre, String descripcion, BigDecimal precio) {
		this.categoriaId = categoriaId;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.precio = precio;
	}

	public void cambiarDisponibilidad(boolean disponible) {
		this.disponible = disponible;
	}

	public Long getId() {
		return id;
	}

	public Long getRestauranteId() {
		return restauranteId;
	}

	public Long getCategoriaId() {
		return categoriaId;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public boolean isDisponible() {
		return disponible;
	}

}
