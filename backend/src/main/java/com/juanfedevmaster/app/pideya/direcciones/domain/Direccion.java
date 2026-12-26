package com.juanfedevmaster.app.pideya.direcciones.domain;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "direcciones")
public class Direccion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;

	private String nombre;

	private String direccion;

	private String indicaciones;

	@Embedded
	private Punto punto;

	private boolean principal;

	protected Direccion() {
	}

	public Direccion(Long usuarioId, boolean principal) {
		this.usuarioId = usuarioId;
		this.principal = principal;
	}

	public void cambiarDatos(String nombre, String direccion, String indicaciones, Punto punto) {
		this.nombre = nombre;
		this.direccion = direccion;
		this.indicaciones = indicaciones;
		this.punto = punto;
	}

	public void cambiarPrincipal(boolean principal) {
		this.principal = principal;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public String getIndicaciones() {
		return indicaciones;
	}

	public Punto getPunto() {
		return punto;
	}

	public boolean isPrincipal() {
		return principal;
	}

}
