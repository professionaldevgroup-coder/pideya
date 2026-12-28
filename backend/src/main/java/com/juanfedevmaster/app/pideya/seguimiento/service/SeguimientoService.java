package com.juanfedevmaster.app.pideya.seguimiento.service;

import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.dto.RecorridoDto;
import com.juanfedevmaster.app.pideya.pedidos.service.RecorridoService;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import com.juanfedevmaster.app.pideya.seguimiento.dto.InicioSeguimientoResponse;
import com.juanfedevmaster.app.pideya.seguimiento.dto.PosicionResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

/** Lo que ve el cliente mientras sigue su pedido. El recorrido se lee una vez, y con él se calcula cada posición. */
@Service
public class SeguimientoService {

	private final RecorridoService recorridoService;

	private final SimuladorEntregaService simuladorEntregaService;

	private final Clock reloj;

	public SeguimientoService(RecorridoService recorridoService, SimuladorEntregaService simuladorEntregaService,
			Clock reloj) {
		this.recorridoService = recorridoService;
		this.simuladorEntregaService = simuladorEntregaService;
		this.reloj = reloj;
	}

	public RecorridoDto consultar(Long usuarioId, Long pedidoId) {
		return recorridoService.consultar(usuarioId, pedidoId);
	}

	public InicioSeguimientoResponse inicio(RecorridoDto recorrido) {
		List<Punto> ruta = recorrido.ruta();
		return new InicioSeguimientoResponse(punto(recorrido.restaurante()), punto(recorrido.destino()),
				ruta == null ? null : ruta.stream().map(this::punto).toList());
	}

	/** Solo consulta la base cuando la moto ya llegó, para saber si el pedido figura como entregado. */
	public PosicionResponse posicion(RecorridoDto recorrido) {
		Instant ahora = reloj.instant();
		if (recorrido.estado() == EstadoPedido.ENTREGADO || llego(recorrido, ahora)
				&& recorridoService.consultarEstado(recorrido.pedidoId()) == EstadoPedido.ENTREGADO) {
			return new PosicionResponse(EstadoPedido.ENTREGADO, null, null, 0);
		}
		long segundosRestantes = simuladorEntregaService.segundosRestantes(recorrido.salida(), recorrido.distanciaKm(),
				recorrido.velocidadKmh(), ahora);
		if (recorrido.ruta() == null) {
			return new PosicionResponse(EstadoPedido.EN_CAMINO, null, null, segundosRestantes);
		}
		PosicionMoto moto = simuladorEntregaService.posicion(recorrido.ruta(), recorrido.salida(),
				recorrido.distanciaKm(), recorrido.velocidadKmh(), ahora);
		return new PosicionResponse(EstadoPedido.EN_CAMINO, punto(moto.punto()), moto.tramo(), segundosRestantes);
	}

	private boolean llego(RecorridoDto recorrido, Instant ahora) {
		return simuladorEntregaService.llego(recorrido.salida(), recorrido.distanciaKm(), recorrido.velocidadKmh(),
				ahora);
	}

	private PuntoDto punto(Punto punto) {
		return new PuntoDto(punto.latitud(), punto.longitud());
	}

}
