package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DescuentoEnvioGratis implements DescuentoCupon {

	@Override
	public TipoCupon tipo() {
		return TipoCupon.ENVIO_GRATIS;
	}

	@Override
	public Optional<BigDecimal> calcular(BigDecimal valor, BigDecimal subtotal, Optional<BigDecimal> costoEnvio) {
		return costoEnvio;
	}

}
