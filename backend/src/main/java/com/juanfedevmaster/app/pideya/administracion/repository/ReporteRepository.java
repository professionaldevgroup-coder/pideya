package com.juanfedevmaster.app.pideya.administracion.repository;

import com.juanfedevmaster.app.pideya.administracion.dto.FilaReporteDto;
import com.juanfedevmaster.app.pideya.pedidos.domain.Pedido;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Solo consulta. Suma en la base los pedidos y reembolsos, sin traerlos a memoria. */
public interface ReporteRepository extends JpaRepository<Pedido, Long> {

	/** Cada pedido cuenta en el momento en que se pagó. Tiene como máximo un reembolso. */
	@Query("""
			SELECT new com.juanfedevmaster.app.pideya.administracion.dto.FilaReporteDto(
				p.contenido.restauranteId,
				MAX(p.contenido.restauranteNombre),
				COUNT(p),
				SUM(CASE WHEN p.estado <> CANCELADO THEN p.contenido.total ELSE 0 END),
				SUM(CASE WHEN p.estado = CANCELADO THEN 1 ELSE 0 END),
				COALESCE(SUM(r.valor), 0),
				SUM(CASE WHEN p.canceladoPor = CLIENTE THEN 1 ELSE 0 END),
				SUM(CASE WHEN p.canceladoPor = RESTAURANTE THEN 1 ELSE 0 END),
				SUM(CASE WHEN p.canceladoPor = SISTEMA THEN 1 ELSE 0 END))
			FROM Pedido p
			JOIN p.cambiosEstado pago
			LEFT JOIN Reembolso r ON r.pedidoId = p.id
			WHERE pago.estado = PAGADO AND pago.fecha >= :desde AND pago.fecha < :hasta
				AND (:restauranteId IS NULL OR p.contenido.restauranteId = :restauranteId)
			GROUP BY p.contenido.restauranteId
			ORDER BY MAX(p.contenido.restauranteNombre), p.contenido.restauranteId""")
	List<FilaReporteDto> porRestaurante(Instant desde, Instant hasta, Long restauranteId);

}
