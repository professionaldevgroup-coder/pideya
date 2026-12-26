package com.juanfedevmaster.app.pideya.acceso.dto;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;

public record UsuarioResponse(String nombre, String correo, Rol rol) {
}
