package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.tarifas.dto.TarifasDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Solo calcula: no accede a la base de datos ni a servicios externos. */
@Service
public class TarifaService {

	/** Recibe la distancia de la ruta sin redondear. Vacío si supera la cobertura máxima. */
	public Optional<BigDecimal> calcularEnvio(BigDecimal distanciaKm, TarifasDto tarifas) {
		if (distanciaKm.compareTo(tarifas.coberturaMaximaKm()) > 0) {
			return Optional.empty();
		}
		BigDecimal kmAdicionales = distanciaKm.subtract(tarifas.distanciaBaseKm())
				.max(BigDecimal.ZERO)
				.setScale(0, RoundingMode.CEILING);
		return Optional.of(tarifas.tarifaBase().add(tarifas.tarifaAdicional().multiply(kmAdicionales)));
	}

}
