package com.juanfedevmaster.app.pideya.notificaciones.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record NotificacionesResponse(
		@Schema(description = "De la más reciente a la más antigua")
		List<NotificacionResponse> notificaciones,
		int pagina,
		@Schema(description = "Cero si no tiene notificaciones")
		int totalPaginas) {
}
