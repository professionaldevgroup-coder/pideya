package com.juanfedevmaster.app.pideya.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record PedidosRestauranteResponse(
		@Schema(description = "Pagados, aceptados, en preparación y en camino. Primero el que se pagó antes")
		List<PedidoRestauranteResponse> porAtender,
		@Schema(description = "Los últimos 50 entregados o cancelados. Primero el que se pagó después")
		List<PedidoRestauranteResponse> terminados) {
}
