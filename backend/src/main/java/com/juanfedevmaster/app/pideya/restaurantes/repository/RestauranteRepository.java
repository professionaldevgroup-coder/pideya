package com.juanfedevmaster.app.pideya.restaurantes.repository;

import com.juanfedevmaster.app.pideya.restaurantes.domain.EstadoRestaurante;
import com.juanfedevmaster.app.pideya.restaurantes.domain.Restaurante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

	List<Restaurante> findByEstadoOrderByNombre(EstadoRestaurante estado);

	Optional<Restaurante> findByUsuarioId(Long usuarioId);

	boolean existsByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

}
