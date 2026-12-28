package com.juanfedevmaster.app.pideya.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record MisPedidosResponse(
		@Schema(description = "Primero los que están en curso y después los terminados, del más reciente al más antiguo")
		List<PedidoResumenResponse> pedidos,
		int pagina,
		@Schema(description = "Cero si el cliente no tiene pedidos")
		int totalPaginas) {
}
