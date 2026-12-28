package com.juanfedevmaster.app.pideya.carrito.dto;

import java.math.BigDecimal;

public record CambioPrecioResponse(String nombre, BigDecimal precioAnterior, BigDecimal precioActual) {
}
