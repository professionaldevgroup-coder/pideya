package com.juanfedevmaster.app.pideya.restaurantes.dto;

import java.util.List;

public record MenuCatalogoResponse(CatalogoResponse restaurante, List<CategoriaResponse> categorias) {
}
