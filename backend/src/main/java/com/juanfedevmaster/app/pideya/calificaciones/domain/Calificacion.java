package com.juanfedevmaster.app.pideya.calificaciones.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "calificaciones")
public class Calificacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long pedidoId;

	private Long restauranteId;

	private int puntaje;

	/** Nulo si solo puso el puntaje. */
	private String comentario;

	private Instant creadaEn;

	protected Calificacion() {
	}

	public Calificacion(Long pedidoId, Long restauranteId, int puntaje, String comentario, Instant creadaEn) {
		this.pedidoId = pedidoId;
		this.restauranteId = restauranteId;
		this.puntaje = puntaje;
		this.comentario = comentario;
		this.creadaEn = creadaEn;
	}

	public int getPuntaje() {
		return puntaje;
	}

	public String getComentario() {
		return comentario;
	}

	public Instant getCreadaEn() {
		return creadaEn;
	}

}
