package com.juanfedevmaster.app.pideya.restaurantes.repository;

import com.juanfedevmaster.app.pideya.restaurantes.domain.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

	List<Producto> findByRestauranteIdOrderByNombre(Long restauranteId);

	Optional<Producto> findByIdAndRestauranteId(Long id, Long restauranteId);

	boolean existsByRestauranteIdAndDisponibleTrue(Long restauranteId);

	boolean existsByCategoriaId(Long categoriaId);

	boolean existsByRestauranteIdAndNombreIgnoreCase(Long restauranteId, String nombre);

	boolean existsByRestauranteIdAndNombreIgnoreCaseAndIdNot(Long restauranteId, String nombre, Long id);

}
