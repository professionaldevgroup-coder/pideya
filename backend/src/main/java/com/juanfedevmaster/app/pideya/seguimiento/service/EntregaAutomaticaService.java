package com.juanfedevmaster.app.pideya.seguimiento.service;

import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoEnCaminoDto;
import com.juanfedevmaster.app.pideya.pedidos.service.RecorridoService;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** Entrega los pedidos cuya moto llegó, cada uno en su propia transacción. No depende de que alguien los siga. */
@Service
public class EntregaAutomaticaService {

	private static final Logger LOG = LoggerFactory.getLogger(EntregaAutomaticaService.class);

	private final RecorridoService recorridoService;

	private final SimuladorEntregaService simuladorEntregaService;

	private final Clock reloj;

	public EntregaAutomaticaService(RecorridoService recorridoService, SimuladorEntregaService simuladorEntregaService,
			Clock reloj) {
		this.recorridoService = recorridoService;
		this.simuladorEntregaService = simuladorEntregaService;
		this.reloj = reloj;
	}

	@Scheduled(fixedDelayString = "${pideya.entrega.envio-posicion}")
	public void entregarLosQueLlegaron() {
		for (PedidoEnCaminoDto pedido : recorridoService.listarEnCamino()) {
			try {
				if (simuladorEntregaService.llego(pedido.salida(), pedido.distanciaKm(), pedido.velocidadKmh(),
						reloj.instant())) {
					recorridoService.entregar(pedido.id());
				}
			} catch (RuntimeException e) {
				LOG.error("No se pudo entregar el pedido {}. Se intentará de nuevo.", pedido.id(), e);
			}
		}
	}

}
