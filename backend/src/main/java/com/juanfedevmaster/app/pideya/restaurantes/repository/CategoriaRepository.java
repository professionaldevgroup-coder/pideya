package com.juanfedevmaster.app.pideya.restaurantes.repository;

import com.juanfedevmaster.app.pideya.restaurantes.domain.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

	List<Categoria> findByRestauranteIdOrderByNombre(Long restauranteId);

	Optional<Categoria> findByIdAndRestauranteId(Long id, Long restauranteId);

	boolean existsByRestauranteIdAndNombreIgnoreCase(Long restauranteId, String nombre);

	boolean existsByRestauranteIdAndNombreIgnoreCaseAndIdNot(Long restauranteId, String nombre, Long id);

}
