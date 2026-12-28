package com.juanfedevmaster.app.pideya.pagos.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.pagos.domain.Pago;
import com.juanfedevmaster.app.pideya.pagos.domain.Reembolso;
import com.juanfedevmaster.app.pideya.pagos.domain.ResultadoPago;
import com.juanfedevmaster.app.pideya.pagos.dto.PagoResponse;
import com.juanfedevmaster.app.pideya.pagos.dto.ReembolsoResponse;
import com.juanfedevmaster.app.pideya.pagos.dto.RespuestaPasarela;
import com.juanfedevmaster.app.pideya.pagos.dto.TarjetaDto;
import com.juanfedevmaster.app.pideya.pagos.repository.PagoRepository;
import com.juanfedevmaster.app.pideya.pagos.repository.ReembolsoRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PagoService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private final PasarelaPagosService pasarelaPagosService;

	private final PagoRepository pagoRepository;

	private final ReembolsoRepository reembolsoRepository;

	private final Clock reloj;

	public PagoService(PasarelaPagosService pasarelaPagosService, PagoRepository pagoRepository,
			ReembolsoRepository reembolsoRepository, Clock reloj) {
		this.pasarelaPagosService = pasarelaPagosService;
		this.pagoRepository = pagoRepository;
		this.reembolsoRepository = reembolsoRepository;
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

	/** Reembolsa el total del pago aprobado. Si la pasarela no responde, se deshace la transacción de quien llama. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void reembolsar(Long pedidoId) {
		Pago pago = pagoRepository.findByPedidoIdAndResultado(pedidoId, ResultadoPago.APROBADO)
				.orElseThrow(() -> new IllegalStateException("El pedido " + pedidoId + " no tiene un pago aprobado"));
		String numeroAprobacion = pasarelaPagosService.reembolsar(pago.getNumeroAprobacion(), pago.getValor());
		reembolsoRepository.save(new Reembolso(pedidoId, pago.getValor(), numeroAprobacion,
				reloj.instant().truncatedTo(ChronoUnit.MILLIS)));
	}

	@Transactional(readOnly = true)
	public Optional<ReembolsoResponse> consultarReembolso(Long pedidoId) {
		return reembolsoRepository.findByPedidoId(pedidoId)
				.map(reembolso -> new ReembolsoResponse(reembolso.getValor(), reembolso.getNumeroAprobacion(),
						LocalDateTime.ofInstant(reembolso.getFecha(), BOGOTA)));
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
