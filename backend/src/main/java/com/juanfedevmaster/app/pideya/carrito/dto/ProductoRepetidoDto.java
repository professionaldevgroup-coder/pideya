package com.juanfedevmaster.app.pideya.carrito.dto;

import java.math.BigDecimal;

/** Una línea de un pedido anterior. El producto es nulo si el restaurante lo eliminó. */
public record ProductoRepetidoDto(Long productoId, String nombre, BigDecimal precioPagado, int cantidad, String nota) {
}
