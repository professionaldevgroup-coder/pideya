package com.juanfedevmaster.app.pideya.seguimiento.dto;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import io.swagger.v3.oas.annotations.media.Schema;

public record PosicionResponse(
		@Schema(description = "EN_CAMINO o ENTREGADO")
		EstadoPedido estado,
		@Schema(description = "Dónde va la moto. Nulo sin ruta o si ya se entregó", nullable = true)
		PuntoDto punto,
		@Schema(description = "Índice del último punto de la ruta por el que pasó. Nulo si no hay punto", nullable = true)
		Integer tramo,
		@Schema(description = "Los que va a esperar el cliente, con la aceleración incluida. Es 0 cuando la moto llegó")
		long segundosRestantes) {
}
