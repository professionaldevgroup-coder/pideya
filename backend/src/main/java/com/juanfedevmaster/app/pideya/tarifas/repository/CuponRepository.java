package com.juanfedevmaster.app.pideya.tarifas.repository;

import com.juanfedevmaster.app.pideya.tarifas.domain.Cupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuponRepository extends JpaRepository<Cupon, Long> {

	List<Cupon> findAllByOrderByIdDesc();

	Optional<Cupon> findByCodigoIgnoreCase(String codigo);

}
