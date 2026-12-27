package com.juanfedevmaster.app.pideya.pagos.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.pagos.domain.Pago;
import com.juanfedevmaster.app.pideya.pagos.dto.PagoResponse;
import com.juanfedevmaster.app.pideya.pagos.dto.RespuestaPasarela;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import com.juanfedevmaster.app.pideya.pagos.repository.PagoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PagoService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private final PasarelaPagosService pasarelaPagosService;

	private final PagoRepository pagoRepository;

	private final Clock reloj;

	public PagoService(PasarelaPagosService pasarelaPagosService, PagoRepository pagoRepository, Clock reloj) {
		this.pasarelaPagosService = pasarelaPagosService;
		this.pagoRepository = pagoRepository;
		this.reloj = reloj;
	}

	/** Registra el intento con cualquier resultado. No lanza excepción si se rechaza o no hay respuesta. */
	public PagoResponse cobrar(Long pedidoId, BigDecimal valor, TarjetaDto tarjeta) {
		Pago pago = new Pago(pedidoId, valor, tarjeta.ultimosDigitos(),
				reloj.instant().truncatedTo(ChronoUnit.MILLIS));
		try {
			RespuestaPasarela respuesta = pasarelaPagosService.cobrar(tarjeta, valor);
			if (respuesta.aprobado()) {
				pago.aprobar(respuesta.numeroAprobacion());
			} else {
				pago.rechazar(respuesta.motivo());
			}
		} catch (ServicioNoDisponibleException e) {
			pago.marcarSinRespuesta(e.getMessage());
		}
		return respuesta(pagoRepository.save(pago));
	}

	@Transactional(readOnly = true)
	public List<PagoResponse> listar(Long pedidoId) {
		return pagoRepository.findByPedidoIdOrderById(pedidoId).stream().map(this::respuesta).toList();
	}

	private PagoResponse respuesta(Pago pago) {
		return new PagoResponse(pago.getResultado(), pago.getMotivo(), pago.getValor(), pago.getUltimosDigitos(),
				pago.getNumeroAprobacion(), LocalDateTime.ofInstant(pago.getFecha(), BOGOTA));
	}

}
