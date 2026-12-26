package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.juanfedevmaster.app.pideya.restaurantes.domain.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record DiaHorarioDto(
		@NotNull(message = "Indica el día")
		DiaSemana dia,

		@Schema(type = "string", example = "18:00")
		@JsonFormat(pattern = "HH:mm")
		LocalTime apertura,

		@Schema(type = "string", example = "02:00")
		@JsonFormat(pattern = "HH:mm")
		LocalTime cierre) {
}
