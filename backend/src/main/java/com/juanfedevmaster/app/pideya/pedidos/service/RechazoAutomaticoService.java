package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.pedidos.repository.PedidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Cancela los pedidos que el restaurante no respondió a tiempo, cada uno en su propia transacción. */
@Service
public class RechazoAutomaticoService {

	private static final Logger LOG = LoggerFactory.getLogger(RechazoAutomaticoService.class);

	private final PedidoRepository pedidoRepository;

	private final PlazoRespuestaService plazoRespuestaService;

	private final CancelacionService cancelacionService;

	public RechazoAutomaticoService(PedidoRepository pedidoRepository, PlazoRespuestaService plazoRespuestaService,
			CancelacionService cancelacionService) {
		this.pedidoRepository = pedidoRepository;
		this.plazoRespuestaService = plazoRespuestaService;
		this.cancelacionService = cancelacionService;
	}

	@Scheduled(fixedDelayString = "${pideya.pedidos.revision}")
	public void cancelarVencidos() {
		for (Long id : pedidoRepository.idsSinRespuesta(plazoRespuestaService.ultimoPagoVencido())) {
			try {
				cancelacionService.cancelarPorTiempo(id);
			} catch (RuntimeException e) {
				LOG.error("No se pudo cancelar por tiempo el pedido {}. Se intentará de nuevo.", id, e);
			}
		}
	}

}
