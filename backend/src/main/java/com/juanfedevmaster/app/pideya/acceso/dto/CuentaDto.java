package com.juanfedevmaster.app.pideya.acceso.dto;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;

public record CuentaDto(Long id, String nombre, String correo, Rol rol, boolean bloqueado) {
}
