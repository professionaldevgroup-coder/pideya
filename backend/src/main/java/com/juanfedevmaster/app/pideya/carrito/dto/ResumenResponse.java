package com.juanfedevmaster.app.pideya.carrito.dto;

import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponAplicadoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Sin cobertura, o si no se pudo verificar, no hay envío, total ni tiempo estimado")
public record ResumenResponse(
		CarritoResponse carrito,
		@Schema(description = "Nulo si el carrito está vacío", nullable = true)
		EstadoCobertura estadoCobertura,
		@Schema(nullable = true)
		BigDecimal distanciaKm,
		@Schema(nullable = true)
		BigDecimal costoEnvio,
		@Schema(description = "Nulo si el cupón es de envío gratis y no se conoce el envío", nullable = true)
		BigDecimal descuento,
		@Schema(description = "Subtotal más envío menos descuento", nullable = true)
		BigDecimal total,
		@Schema(description = "Preparación más recorrido", nullable = true)
		Integer minutosEstimados,
		@Schema(description = "Nulo si no hay un cupón aplicado", nullable = true)
		CuponAplicadoDto cupon,
		@Schema(description = "Lo que hay que corregir en el carrito para poder pedir")
		List<String> impedimentos) {

	public static ResumenResponse vacio() {
		return new ResumenResponse(CarritoResponse.vacio(), null, null, null, BigDecimal.ZERO, null, null, null,
				List.of());
	}

}
