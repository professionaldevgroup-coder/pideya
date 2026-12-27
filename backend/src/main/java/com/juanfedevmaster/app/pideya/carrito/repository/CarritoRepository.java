package com.juanfedevmaster.app.pideya.carrito.repository;

import com.juanfedevmaster.app.pideya.carrito.domain.Carrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {

	Optional<Carrito> findByUsuarioId(Long usuarioId);

}
