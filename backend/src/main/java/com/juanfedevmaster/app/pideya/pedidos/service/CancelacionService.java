package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.pagos.service.PagoService;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.ResponsableCancelacion;
import com.juanfedevmaster.app.pideya.pedidos.repository.PedidoRepository;
import com.juanfedevmaster.app.pideya.tarifas.service.CuponService;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Cancela, devuelve el cupón y reembolsa en una sola transacción: o todo o nada. */
@Service
@Transactional
public class CancelacionService {

	private final PedidoRepository pedidoRepository;

	private final CuponService cuponService;

	private final PagoService pagoService;

	private final Clock reloj;

	private final AvisoPedidoService avisoPedidoService;

	public CancelacionService(PedidoRepository pedidoRepository, CuponService cuponService, PagoService pagoService,
			Clock reloj,
			AvisoPedidoService avisoPedidoService) {
		this.pedidoRepository = pedidoRepository;
		this.cuponService = cuponService;
		this.pagoService = pagoService;
		this.reloj = reloj;
		this.avisoPedidoService = avisoPedidoService;
	}

	/** El pedido debe estar bloqueado por la transacción de quien llama. El motivo solo existe si rechaza el restaurante. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void cancelar(Pedido pedido, ResponsableCancelacion responsable, String motivo) {
		boolean pagado = !pedido.estaSinPagar();
		pedido.cancelar(responsable, motivo, reloj.instant().truncatedTo(ChronoUnit.MILLIS));
		pedidoRepository.flush();
		if (pagado) {
			cuponService.devolverUso(pedido.getId());
		}
		avisoPedidoService.avisar(pedido);
		if (pagado) {
			// De último: si algo anterior falla, no se alcanza a pedir a la pasarela
			pagoService.reembolsar(pedido.getId());
		}
	}

	/** No hace nada si el restaurante o el cliente actuaron mientras se esperaba el bloqueo. */
	public void cancelarPorTiempo(Long id) {
		Pedido pedido = pedidoRepository.findConBloqueoById(id)
				.orElseThrow(() -> new NoEncontradoException("El pedido no existe"));
		if (pedido.getEstado() == EstadoPedido.PAGADO) {
			cancelar(pedido, ResponsableCancelacion.SISTEMA, null);
		}
	}

}
