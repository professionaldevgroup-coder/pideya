package com.juanfedevmaster.app.pideya.administracion.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoUsuarioRequest(@NotNull(message = "Indica si la cuenta queda bloqueada") Boolean bloqueado) {
}
