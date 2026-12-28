package com.juanfedevmaster.app.pideya.calificaciones.repository;

import com.juanfedevmaster.app.pideya.calificaciones.domain.Calificacion;
import com.juanfedevmaster.app.pideya.calificaciones.dto.SumaCalificacionesDto;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

	boolean existsByPedidoId(Long pedidoId);

	Optional<Calificacion> findByPedidoId(Long pedidoId);

	Page<Calificacion> findByRestauranteIdAndComentarioNotNullOrderByCreadaEnDescIdDesc(Long restauranteId,
			Pageable pagina);

	/** Una sola consulta para todos los restaurantes pedidos. Los que no tienen calificaciones no vienen. */
	@Query("""
			select new com.juanfedevmaster.app.pideya.calificaciones.dto.SumaCalificacionesDto(
				c.restauranteId, sum(c.puntaje), count(c), count(c.comentario))
			from Calificacion c
			where c.restauranteId in :restauranteIds
			group by c.restauranteId
			""")
	List<SumaCalificacionesDto> sumar(Collection<Long> restauranteIds);

}
