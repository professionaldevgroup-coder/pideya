package com.juanfedevmaster.app.pideya.seguimiento.service;

import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;

/** El tramo es el índice del último punto de la ruta por el que pasó. */
public record PosicionMoto(Punto punto, int tramo) {
}
