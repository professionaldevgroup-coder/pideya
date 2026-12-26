package com.juanfedevmaster.app.pideya.restaurantes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record HorarioRequest(
		@Schema(description = "Solo los días que abre. Los demás quedan cerrados")
		@NotNull(message = "Envía los días")
		List<@NotNull @Valid DiaHorarioDto> dias) {
}
