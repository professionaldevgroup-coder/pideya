package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.restaurantes.domain.EstadoRestaurante;
import com.juanfedevmaster.app.pideya.restaurantes.domain.TipoComida;
import java.math.BigDecimal;
import java.util.List;

public record MiRestauranteResponse(String nombre, String descripcion, TipoComida tipoComida, String telefono,
		String direccion, BigDecimal pedidoMinimo, EstadoRestaurante estado, List<DiaHorarioDto> horario,
		boolean abiertoAhora, boolean admitePedidos, List<String> avisos) {
}
