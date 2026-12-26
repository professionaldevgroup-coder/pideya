package com.juanfedevmaster.app.pideya.direcciones.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Optional;

/** Distancia de ruta ya consultada. Guarda los puntos usados para saber si todavía sirve. */
@Entity
@Table(name = "distancias_ruta")
public class DistanciaRuta {

	@EmbeddedId
	private DistanciaRutaId id;

	@Embedded
	@AttributeOverride(name = "latitud", column = @Column(name = "direccion_latitud"))
	@AttributeOverride(name = "longitud", column = @Column(name = "direccion_longitud"))
	private Punto puntoDireccion;

	@Embedded
	@AttributeOverride(name = "latitud", column = @Column(name = "restaurante_latitud"))
	@AttributeOverride(name = "longitud", column = @Column(name = "restaurante_longitud"))
	private Punto puntoRestaurante;

	private BigDecimal metros;

	protected DistanciaRuta() {
	}

	/** Sin metros, no hay una ruta entre los dos puntos. */
	public DistanciaRuta(DistanciaRutaId id, Punto puntoDireccion, Punto puntoRestaurante, BigDecimal metros) {
		this.id = id;
		this.puntoDireccion = puntoDireccion;
		this.puntoRestaurante = puntoRestaurante;
		this.metros = metros;
	}

	public boolean esEntre(Punto direccion, Punto restaurante) {
		return puntoDireccion.equals(direccion) && puntoRestaurante.equals(restaurante);
	}

	public Long getRestauranteId() {
		return id.restauranteId();
	}

	public Optional<BigDecimal> getMetros() {
		return Optional.ofNullable(metros);
	}

}
