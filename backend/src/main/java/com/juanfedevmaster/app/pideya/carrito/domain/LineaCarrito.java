package com.juanfedevmaster.app.pideya.carrito.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "lineas_carrito")
public class LineaCarrito {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Nulo si el restaurante eliminó el producto. */
	private Long productoId;

	private String nombreProducto;

	/** El último precio que el cliente vio: al agregar o al aceptar un cambio. */
	private BigDecimal precioReferencia;

	private int cantidad;

	private String nota;

	protected LineaCarrito() {
	}

	LineaCarrito(Long productoId, String nombreProducto, BigDecimal precio, int cantidad, String nota) {
		this.productoId = productoId;
		this.nombreProducto = nombreProducto;
		this.precioReferencia = precio;
		this.cantidad = cantidad;
		this.nota = nota;
	}

	public void aceptarPrecio(BigDecimal precio) {
		precioReferencia = precio;
	}

	void cambiar(int cantidad, String nota) {
		this.cantidad = cantidad;
		this.nota = nota;
	}

	boolean es(Long productoId, String nota) {
		return productoId.equals(this.productoId) && nota.equals(this.nota);
	}

	public Long getId() {
		return id;
	}

	public Long getProductoId() {
		return productoId;
	}

	public String getNombreProducto() {
		return nombreProducto;
	}

	public BigDecimal getPrecioReferencia() {
		return precioReferencia;
	}

	public int getCantidad() {
		return cantidad;
	}

	public String getNota() {
		return nota;
	}

}
