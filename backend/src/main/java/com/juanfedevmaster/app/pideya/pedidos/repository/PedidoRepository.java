package com.juanfedevmaster.app.pideya.pedidos.repository;

import com.juanfedevmaster.app.pideya.pedidos.domain.EstadoPedido;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoEnCaminoDto;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

	Optional<Pedido> findByIdAndUsuarioId(Long id, Long usuarioId);

	/** Otra petición sobre el mismo pedido espera hasta que termine esta transacción. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Pedido> findConBloqueoByIdAndUsuarioId(Long id, Long usuarioId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Pedido> findConBloqueoByUsuarioIdAndEstado(Long usuarioId, EstadoPedido estado);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Pedido> findConBloqueoById(Long id);

	Optional<Pedido> findByIdAndContenidoRestauranteId(Long id, Long restauranteId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Pedido> findConBloqueoByIdAndContenidoRestauranteId(Long id, Long restauranteId);

	/** Solo los que se pagaron alguna vez, del pago más antiguo al más reciente. */
	@Query("""
			SELECT p FROM Pedido p JOIN p.cambiosEstado pago
			WHERE p.contenido.restauranteId = :restauranteId AND p.estado IN :estados AND pago.estado = PAGADO
			ORDER BY pago.fecha, p.id""")
	List<Pedido> pagadosMasAntiguosPrimero(Long restauranteId, Collection<EstadoPedido> estados);

	/** Solo los que se pagaron alguna vez, del pago más reciente al más antiguo. */
	@Query("""
			SELECT p FROM Pedido p JOIN p.cambiosEstado pago
			WHERE p.contenido.restauranteId = :restauranteId AND p.estado IN :estados AND pago.estado = PAGADO
			ORDER BY pago.fecha DESC, p.id DESC""")
	List<Pedido> pagadosMasRecientesPrimero(Long restauranteId, Collection<EstadoPedido> estados, Limit limite);

	/** Pagados en ese instante o antes que el restaurante no ha aceptado ni rechazado. */
	@Query("""
			SELECT p.id FROM Pedido p JOIN p.cambiosEstado pago
			WHERE p.estado = PAGADO AND pago.estado = PAGADO AND pago.fecha <= :pagadosHasta
			ORDER BY pago.fecha, p.id""")
	List<Long> idsSinRespuesta(Instant pagadosHasta);

	/** Los que no guardaron su velocidad al salir usan la que se recibe. */
	@Query("""
			SELECT new com.juanfedevmaster.app.pideya.pedidos.dto.PedidoEnCaminoDto(
				p.id, despacho.fecha, p.contenido.distanciaKm, COALESCE(r.velocidadKmh, :velocidadKmh))
			FROM Pedido p JOIN p.cambiosEstado despacho LEFT JOIN Recorrido r ON r.pedidoId = p.id
			WHERE p.estado = EN_CAMINO AND despacho.estado = EN_CAMINO
			ORDER BY despacho.fecha, p.id""")
	List<PedidoEnCaminoDto> enCamino(BigDecimal velocidadKmh);

}
