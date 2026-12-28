package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import java.math.BigDecimal;
import java.time.Instant;

/** Lo que la lista lee de la base, en una sola consulta. */
public record PedidoFilaDto(Long id, EstadoPedido estado, String restauranteNombre, Instant creadoEn,
		BigDecimal total) {
}
