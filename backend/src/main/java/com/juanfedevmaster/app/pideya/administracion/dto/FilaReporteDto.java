package com.juanfedevmaster.app.pideya.administracion.dto;

import java.math.BigDecimal;

public record FilaReporteDto(Long restauranteId, String restauranteNombre, long pedidos, BigDecimal ventas,
		long cancelaciones, BigDecimal reembolsado, long canceladosPorCliente, long canceladosPorRestaurante,
		long canceladosPorTiempo) {
}
