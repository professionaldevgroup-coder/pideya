package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Un pedido despachado, con lo necesario para seguirlo. La ruta es nula si no se pudo obtener. */
public record RecorridoDto(
		Long pedidoId,
		EstadoPedido estado,
		Instant salida,
		BigDecimal distanciaKm,
		BigDecimal velocidadKmh,
		Punto restaurante,
		Punto destino,
		List<Punto> ruta) {
}
