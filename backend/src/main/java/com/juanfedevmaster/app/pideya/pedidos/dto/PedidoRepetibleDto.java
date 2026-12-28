package com.juanfedevmaster.app.pideya.pedidos.dto;

import com.juanfedevmaster.app.pideya.carrito.dto.ProductoRepetidoDto;
import java.util.List;

public record PedidoRepetibleDto(Long restauranteId, List<ProductoRepetidoDto> productos) {
}
