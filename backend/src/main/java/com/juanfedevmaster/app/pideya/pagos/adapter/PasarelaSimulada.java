package com.juanfedevmaster.app.pideya.pagos.adapter;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.pagos.dto.RespuestaPasarela;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import com.juanfedevmaster.app.pideya.pagos.service.PasarelaPagosService;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Pasarela simulada: el número de la tarjeta decide el resultado. Aprueba los que no son de prueba. */
@Component
class PasarelaSimulada implements PasarelaPagosService {

	private static final String RECHAZADA = "4000000000000002";

	private static final String SIN_FONDOS = "4000000000009995";

	private static final String SIN_RESPUESTA = "4000000000000408";

	private final Duration espera;

	PasarelaSimulada(@Value("${pideya.pagos.espera}") Duration espera) {
		this.espera = espera;
	}

	@Override
	public RespuestaPasarela cobrar(TarjetaDto tarjeta, BigDecimal valor) {
		return switch (tarjeta.numero()) {
			case RECHAZADA -> RespuestaPasarela.rechazada("El banco rechazó la tarjeta. Prueba con otra.");
			case SIN_FONDOS -> RespuestaPasarela.rechazada("La tarjeta no tiene fondos suficientes. Prueba con otra.");
			case SIN_RESPUESTA -> throw sinRespuesta();
			default -> RespuestaPasarela.aprobada(nuevoNumero());
		};
	}

	/** Siempre se aprueba. */
	@Override
	public String reembolsar(String numeroAprobacion, BigDecimal valor) {
		return nuevoNumero();
	}

	private String nuevoNumero() {
		return UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
	}

	private ServicioNoDisponibleException sinRespuesta() {
		try {
			Thread.sleep(espera);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		return new ServicioNoDisponibleException(
				"La pasarela de pagos no respondió. No se hizo ningún cobro: intenta de nuevo.");
	}

}
