package com.juanfedevmaster.app.pideya.administracion.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteResponse(LocalDate desde, LocalDate hasta, List<FilaReporteDto> restaurantes, CifrasDto totales) {
}
