package com.juanfedevmaster.app.pideya.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record RepeticionResponse(
		@Schema(description = "Productos agotados o eliminados")
		List<String> noAgregados,
		List<CambioPrecioResponse> cambiosPrecio) {
}
