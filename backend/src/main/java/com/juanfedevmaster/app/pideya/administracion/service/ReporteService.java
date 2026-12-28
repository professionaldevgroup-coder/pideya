package com.juanfedevmaster.app.pideya.administracion.service;

import com.juanfedevmaster.app.pideya.administracion.dto.CifrasDto;
import com.juanfedevmaster.app.pideya.administracion.dto.FilaReporteDto;
import com.juanfedevmaster.app.pideya.administracion.dto.ReporteResponse;
import com.juanfedevmaster.app.pideya.administracion.repository.ReporteRepository;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final int DIAS_POR_DEFECTO = 30;

	private final ReporteRepository reporteRepository;

	private final Clock reloj;

	public ReporteService(ReporteRepository reporteRepository, Clock reloj) {
		this.reporteRepository = reporteRepository;
		this.reloj = reloj;
	}

	/** Días de Bogotá, ambos completos. Sin fechas, los últimos 30 días con hoy incluido. */
	@Transactional(readOnly = true)
	public ReporteResponse consultar(LocalDate desde, LocalDate hasta, Long restauranteId) {
		if (desde == null && hasta == null) {
			hasta = LocalDate.now(reloj.withZone(BOGOTA));
			desde = hasta.minusDays(DIAS_POR_DEFECTO - 1);
		}
		if (desde == null) {
			throw new DatoInvalidoException("desde", "Elige la fecha inicial");
		}
		if (hasta == null) {
			throw new DatoInvalidoException("hasta", "Elige la fecha final");
		}
		if (desde.isAfter(hasta)) {
			throw new DatoInvalidoException("desde", "La fecha inicial no puede ser posterior a la final");
		}
		List<FilaReporteDto> filas = reporteRepository.porRestaurante(inicioDe(desde), inicioDe(hasta.plusDays(1)),
				restauranteId);
		return new ReporteResponse(desde, hasta, filas, totales(filas));
	}

	private Instant inicioDe(LocalDate dia) {
		return dia.atStartOfDay(BOGOTA).toInstant();
	}

	private CifrasDto totales(List<FilaReporteDto> filas) {
		return new CifrasDto(contar(filas, FilaReporteDto::pedidos), sumar(filas, FilaReporteDto::ventas),
				contar(filas, FilaReporteDto::cancelaciones), sumar(filas, FilaReporteDto::reembolsado),
				contar(filas, FilaReporteDto::canceladosPorCliente),
				contar(filas, FilaReporteDto::canceladosPorRestaurante),
				contar(filas, FilaReporteDto::canceladosPorTiempo));
	}

	private long contar(List<FilaReporteDto> filas, ToLongFunction<FilaReporteDto> cifra) {
		return filas.stream().mapToLong(cifra).sum();
	}

	private BigDecimal sumar(List<FilaReporteDto> filas, Function<FilaReporteDto, BigDecimal> valor) {
		return filas.stream().map(valor).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

}
