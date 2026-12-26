package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.restaurantes.domain.EstadoRestaurante;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(@NotNull(message = "Indica el estado") EstadoRestaurante estado) {
}
