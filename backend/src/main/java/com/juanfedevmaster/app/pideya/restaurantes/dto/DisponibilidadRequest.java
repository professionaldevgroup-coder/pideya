package com.juanfedevmaster.app.pideya.restaurantes.dto;

import jakarta.validation.constraints.NotNull;

public record DisponibilidadRequest(@NotNull(message = "Indica si está disponible") Boolean disponible) {
}
