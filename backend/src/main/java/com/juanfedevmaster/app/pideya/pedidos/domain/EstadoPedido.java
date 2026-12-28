package com.juanfedevmaster.app.pideya.pedidos.domain;

public enum EstadoPedido {
	CREADO("sin pagar"),
	PAGADO("pagado"),
	ACEPTADO("aceptado"),
	EN_PREPARACION("en preparación"),
	EN_CAMINO("en camino"),
	ENTREGADO("entregado"),
	CANCELADO("cancelado");

	private final String nombre;

	EstadoPedido(String nombre) {
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}

	public boolean puedePasarA(EstadoPedido nuevo) {
		return switch (this) {
			case CREADO -> nuevo == PAGADO || nuevo == CANCELADO;
			case PAGADO -> nuevo == ACEPTADO || nuevo == CANCELADO;
			case ACEPTADO -> nuevo == EN_PREPARACION || nuevo == CANCELADO;
			case EN_PREPARACION -> nuevo == EN_CAMINO;
			case EN_CAMINO -> nuevo == ENTREGADO;
			case ENTREGADO, CANCELADO -> false;
		};
	}

}
