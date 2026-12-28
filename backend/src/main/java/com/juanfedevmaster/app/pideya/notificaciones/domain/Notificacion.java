package com.juanfedevmaster.app.pideya.notificaciones.domain;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notificaciones")
public class Notificacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;

	private Long pedidoId;

	@Enumerated(EnumType.STRING)
	private EstadoPedido estado;

	private String mensaje;

	private Instant creadaEn;

	private boolean leida;

	protected Notificacion() {
	}

	public Notificacion(Long usuarioId, Long pedidoId, EstadoPedido estado, String mensaje, Instant creadaEn) {
		this.usuarioId = usuarioId;
		this.pedidoId = pedidoId;
		this.estado = estado;
		this.mensaje = mensaje;
		this.creadaEn = creadaEn;
	}

	public void marcarLeida() {
		leida = true;
	}

	public Long getId() {
		return id;
	}

	public Long getPedidoId() {
		return pedidoId;
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public String getMensaje() {
		return mensaje;
	}

	public Instant getCreadaEn() {
		return creadaEn;
	}

	public boolean isLeida() {
		return leida;
	}

}
