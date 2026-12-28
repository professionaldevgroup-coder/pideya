package com.juanfedevmaster.app.pideya.pedidos.domain;

import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** La velocidad y la ruta con las que salió un pedido. No cambian durante el recorrido. */
@Entity
@Table(name = "recorridos")
public class Recorrido {

	@Id
	private Long pedidoId;

	private BigDecimal velocidadKmh;

	/** Nula si el servicio de mapas no la entregó. */
	@JdbcTypeCode(SqlTypes.JSON_ARRAY)
	private List<Punto> ruta;

	protected Recorrido() {
	}

	public Recorrido(Long pedidoId, BigDecimal velocidadKmh, List<Punto> ruta) {
		this.pedidoId = pedidoId;
		this.velocidadKmh = velocidadKmh;
		this.ruta = ruta;
	}

	public BigDecimal getVelocidadKmh() {
		return velocidadKmh;
	}

	public List<Punto> getRuta() {
		return ruta;
	}

}
