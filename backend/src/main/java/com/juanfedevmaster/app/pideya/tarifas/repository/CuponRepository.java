package com.juanfedevmaster.app.pideya.tarifas.repository;

import com.juanfedevmaster.app.pideya.tarifas.domain.Cupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CuponRepository extends JpaRepository<Cupon, Long> {

	List<Cupon> findAllByOrderByIdDesc();

	Optional<Cupon> findByCodigoIgnoreCase(String codigo);

	/**
	 * Bloquea el cupón hasta que termine la transacción. No es FOR UPDATE porque también frenaría a quien solo lo
	 * aplica a su carrito.
	 */
	@Query(value = "SELECT id FROM cupones WHERE id = :id FOR NO KEY UPDATE", nativeQuery = true)
	Long bloquear(Long id);

}
