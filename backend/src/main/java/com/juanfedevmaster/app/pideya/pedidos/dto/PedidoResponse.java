package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.pagos.dto.PagoResponse;
import com.juanfedevmaster.app.pideya.pagos.dto.ReembolsoResponse;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Los datos son los que se guardaron con el pedido, aunque después cambien el menú o la dirección")
public record PedidoResponse(
		Long id,
		EstadoPedido estado,
		String restauranteNombre,
		@Schema(description = "Nulo si el cliente eliminó la dirección", nullable = true)
		Long direccionId,
		String direccion,
		@Schema(nullable = true)
		String indicaciones,
		PuntoDto punto,
		BigDecimal distanciaKm,
		int minutosEstimados,
		List<LineaPedidoResponse> lineas,
		BigDecimal subtotal,
		BigDecimal costoEnvio,
		BigDecimal descuento,
		@Schema(description = "Nulo si ningún cupón descontó", nullable = true)
		String cuponCodigo,
		BigDecimal total,
		@Schema(description = "En orden, del más antiguo al más reciente")
		List<CambioEstadoResponse> cambiosEstado,
		@Schema(description = "Intentos que llegaron a la pasarela, en orden")
		List<PagoResponse> pagos,
		@Schema(description = "Si el cliente lo puede cancelar en este momento")
		boolean cancelable,
		@Schema(description = "Nulo si no se canceló", nullable = true)
		CancelacionResponse cancelacion,
		@Schema(description = "Nulo si no se canceló o nunca se pagó", nullable = true)
		ReembolsoResponse reembolso) {
}
