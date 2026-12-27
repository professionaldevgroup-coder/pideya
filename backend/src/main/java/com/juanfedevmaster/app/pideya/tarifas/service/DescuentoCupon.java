package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import java.math.BigDecimal;
import java.util.Optional;

/** Cómo descuenta un tipo de cupón. Solo calcula. */
public interface DescuentoCupon {

	TipoCupon tipo();

	/** El envío está vacío si no se conoce. El resultado está vacío si depende de ese envío. */
	Optional<BigDecimal> calcular(BigDecimal valor, BigDecimal subtotal, Optional<BigDecimal> costoEnvio);

}
