package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DescuentoPorcentaje implements DescuentoCupon {

	@Override
	public TipoCupon tipo() {
		return TipoCupon.PORCENTAJE;
	}

	/** Al peso más cercano, y la mitad hacia arriba. */
	@Override
	public Optional<BigDecimal> calcular(BigDecimal valor, BigDecimal subtotal, Optional<BigDecimal> costoEnvio) {
		return Optional.of(subtotal.multiply(valor).movePointLeft(2).setScale(0, RoundingMode.HALF_UP));
	}

}
