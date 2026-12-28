package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.carrito.dto.RepeticionResponse;
import com.juanfedevmaster.app.pideya.carrito.service.CarritoService;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRepetibleDto;
import com.juanfedevmaster.app.pideya.pedidos.dto.RepeticionRequest;
import org.springframework.stereotype.Service;

/**
 * Pasa un pedido terminado al carrito, sin crear pedidos ni cobrar. Sin transacción propia, para no retener una
 * conexión a la base mientras responde el servicio de mapas.
 */
@Service
public class RepeticionService {

	private final PedidoService pedidoService;

	private final CarritoService carritoService;

	public RepeticionService(PedidoService pedidoService, CarritoService carritoService) {
		this.pedidoService = pedidoService;
		this.carritoService = carritoService;
	}

	public RepeticionResponse repetir(Long usuarioId, Long pedidoId, RepeticionRequest datos) {
		PedidoRepetibleDto pedido = pedidoService.consultarParaRepetir(usuarioId, pedidoId);
		return carritoService.reemplazar(usuarioId, pedido.restauranteId(), datos.direccionId(), pedido.productos(),
				datos.reemplazar());
	}

}
