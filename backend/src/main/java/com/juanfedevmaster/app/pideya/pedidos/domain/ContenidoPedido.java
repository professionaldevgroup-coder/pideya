package com.juanfedevmaster.app.pideya.pedidos.domain;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Copia de lo que el cliente vio en el resumen, sin las líneas. Dos copias con los mismos datos son iguales. */
@Embeddable
public record ContenidoPedido(
		Long restauranteId,
		String restauranteNombre,
		double restauranteLatitud,
		double restauranteLongitud,
		Long direccionId,
		String direccion,
		String indicaciones,
		double latitud,
		double longitud,
		BigDecimal distanciaKm,
		int tiempoEstimadoMinutos,
		BigDecimal subtotal,
		BigDecimal costoEnvio,
		BigDecimal descuento,
		Long cuponId,
		String cuponCodigo,
		BigDecimal total) {

	/** BigDecimal distingue 2.1 de 2.10: sin esto, una copia leída de la base podría no ser igual a una calculada. */
	public ContenidoPedido {
		distanciaKm = distanciaKm.stripTrailingZeros();
		if (distanciaKm.scale() < 0) {
			distanciaKm = distanciaKm.setScale(0, RoundingMode.UNNECESSARY);
		}
		subtotal = subtotal.setScale(0, RoundingMode.UNNECESSARY);
		costoEnvio = costoEnvio.setScale(0, RoundingMode.UNNECESSARY);
		descuento = descuento.setScale(0, RoundingMode.UNNECESSARY);
		total = total.setScale(0, RoundingMode.UNNECESSARY);
	}

}
