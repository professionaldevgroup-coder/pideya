package com.juanfedevmaster.app.pideya.pedidos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "lineas_pedido")
public class LineaPedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Nulo si el restaurante eliminó el producto después. */
	private Long productoId;

	private String nombreProducto;

	private BigDecimal precio;

	private int cantidad;

	private String nota;

	protected LineaPedido() {
	}

	public LineaPedido(Long productoId, String nombreProducto, BigDecimal precio, int cantidad, String nota) {
		this.productoId = productoId;
		this.nombreProducto = nombreProducto;
		this.precio = precio;
		this.cantidad = cantidad;
		this.nota = nota;
	}

	boolean esIgualA(LineaPedido otra) {
		return Objects.equals(productoId, otra.productoId) && nombreProducto.equals(otra.nombreProducto)
				&& precio.compareTo(otra.precio) == 0 && cantidad == otra.cantidad && nota.equals(otra.nota);
	}

	public Long getProductoId() {
		return productoId;
	}

	public String getNombreProducto() {
		return nombreProducto;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public int getCantidad() {
		return cantidad;
	}

	public String getNota() {
		return nota;
	}

	public BigDecimal getValor() {
		return precio.multiply(BigDecimal.valueOf(cantidad));
	}

}
