package com.juanfedevmaster.app.pideya.direcciones.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public record DistanciaRutaId(Long direccionId, Long restauranteId) {
}
