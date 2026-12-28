package com.juanfedevmaster.app.pideya.calificaciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record ComentariosResponse(
		PromedioDto resumen,
		@Schema(description = "Solo las que tienen texto, de la más reciente a la más antigua")
		List<CalificacionResponse> comentarios,
		int pagina,
		@Schema(description = "Cero si no hay comentarios")
		int totalPaginas) {
}
