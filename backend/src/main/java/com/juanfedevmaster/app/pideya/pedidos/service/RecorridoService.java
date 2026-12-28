package com.juanfedevmaster.app.pideya.pedidos.service;

import com.juanfedevmaster.app.pideya.compartido.config.EntregaProperties;
import com.juanfedevmaster.app.pideya.compartido.error.EstadoCambiadoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.pedidos.domain.ContenidoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Recorrido;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoEnCaminoDto;
import com.juanfedevmaster.app.pideya.pedidos.dto.RecorridoDto;
import com.juanfedevmaster.app.pideya.pedidos.repository.PedidoRepository;
import com.juanfedevmaster.app.pideya.pedidos.repository.RecorridoRepository;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Los pedidos que ya salieron del restaurante. Los que no guardaron su velocidad usan la configurada. */
@Service
@Transactional
public class RecorridoService {

	private final PedidoRepository pedidoRepository;

	private final RecorridoRepository recorridoRepository;

	private final EntregaProperties entrega;

	private final Clock reloj;

	private final AvisoPedidoService avisoPedidoService;

	public RecorridoService(PedidoRepository pedidoRepository, RecorridoRepository recorridoRepository,
			EntregaProperties entrega, Clock reloj,
			AvisoPedidoService avisoPedidoService) {
		this.pedidoRepository = pedidoRepository;
		this.recorridoRepository = recorridoRepository;
		this.entrega = entrega;
		this.reloj = reloj;
		this.avisoPedidoService = avisoPedidoService;
	}

	/** Solo los del cliente de la sesión: lo ajeno responde como inexistente. */
	@Transactional(readOnly = true)
	public RecorridoDto consultar(Long usuarioId, Long id) {
		Pedido pedido = pedidoRepository.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::inexistente);
		EstadoPedido estado = pedido.getEstado();
		ContenidoPedido contenido = pedido.getContenido();
		Optional<Recorrido> recorrido = recorridoRepository.findById(id);
		return new RecorridoDto(id, estado,
				pedido.getDespachadoEn().orElseThrow(() -> new EstadoCambiadoException(
						"Tu pedido no está en camino: está " + estado.getNombre() + ".", estado.name())),
				contenido.distanciaKm(),
				recorrido.map(Recorrido::getVelocidadKmh).orElseGet(entrega::velocidadSimuladaKmh),
				new Punto(contenido.restauranteLatitud(), contenido.restauranteLongitud()),
				new Punto(contenido.latitud(), contenido.longitud()),
				recorrido.map(Recorrido::getRuta).orElse(null));
	}

	@Transactional(readOnly = true)
	public EstadoPedido consultarEstado(Long id) {
		return pedidoRepository.findById(id).orElseThrow(this::inexistente).getEstado();
	}

	@Transactional(readOnly = true)
	public List<PedidoEnCaminoDto> listarEnCamino() {
		return pedidoRepository.enCamino(entrega.velocidadSimuladaKmh());
	}

	/** Si ya se entregó, no hace nada. */
	public void entregar(Long id) {
		pedidoRepository.findConBloqueoById(id)
				.filter(pedido -> pedido.getEstado() == EstadoPedido.EN_CAMINO)
				.ifPresent(pedido -> {
					pedido.entregar(reloj.instant().truncatedTo(ChronoUnit.MILLIS));
					avisoPedidoService.avisar(pedido);
				});
	}

	private NoEncontradoException inexistente() {
		return new NoEncontradoException("El pedido no existe");
	}

}
