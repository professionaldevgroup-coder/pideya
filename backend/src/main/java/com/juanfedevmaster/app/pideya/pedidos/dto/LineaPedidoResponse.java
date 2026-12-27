package com.juanfedevmaster.app.pideya.pedidos.dto;

import java.math.BigDecimal;

public record LineaPedidoResponse(String nombre, BigDecimal precio, int cantidad, String nota, BigDecimal valor) {
}
