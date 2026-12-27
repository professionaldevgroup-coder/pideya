package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DescuentoValorFijo implements DescuentoCupon {

	@Override
	public TipoCupon tipo() {
		return TipoCupon.VALOR_FIJO;
	}

	@Override
	public Optional<BigDecimal> calcular(BigDecimal valor, BigDecimal subtotal, Optional<BigDecimal> costoEnvio) {
		return Optional.of(valor.min(subtotal));
	}

}
