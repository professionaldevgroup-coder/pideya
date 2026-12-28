package com.juanfedevmaster.app.pideya.pedidos.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PedidoEnCaminoDto(Long id, Instant salida, BigDecimal distanciaKm, BigDecimal velocidadKmh) {
}
