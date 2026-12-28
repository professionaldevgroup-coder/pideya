package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.direcciones.service.MapasService;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRestauranteResponse;
import java.util.List;
import org.springframework.stereotype.Service;

/** Sin transacción propia: el pedido no queda bloqueado mientras responde el servicio de mapas. */
@Service
public class DespachoService {

	private final PedidoRestauranteService pedidoRestauranteService;

	private final MapasService mapasService;

	public DespachoService(PedidoRestauranteService pedidoRestauranteService, MapasService mapasService) {
		this.pedidoRestauranteService = pedidoRestauranteService;
		this.mapasService = mapasService;
	}

	public PedidoRestauranteResponse despachar(Long usuarioId, Long id) {
		ContenidoPedido contenido = pedidoRestauranteService.consultarParaDespachar(usuarioId, id);
		return pedidoRestauranteService.despachar(usuarioId, id, consultarRuta(contenido));
	}

	/** Nula si falla: el pedido sale de todas formas, y el cliente lo sigue en texto. */
	private List<Punto> consultarRuta(ContenidoPedido contenido) {
		try {
			return mapasService.ruta(new Punto(contenido.restauranteLatitud(), contenido.restauranteLongitud()),
					new Punto(contenido.latitud(), contenido.longitud()));
		} catch (ServicioNoDisponibleException e) {
			return null;
		}
	}

}
