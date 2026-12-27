package com.juanfedevmaster.app.pideya.pagos.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.pagos.dto.RespuestaPasarela;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import java.math.BigDecimal;

public interface PasarelaPagosService {

	/**
	 * Aprueba o rechaza el cobro, en pesos colombianos.
	 *
	 * @throws ServicioNoDisponibleException si la pasarela no responde: no hubo cobro
	 */
	RespuestaPasarela cobrar(TarjetaDto tarjeta, BigDecimal valor);

}
