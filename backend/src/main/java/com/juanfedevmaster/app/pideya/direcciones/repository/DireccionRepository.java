package com.juanfedevmaster.app.pideya.direcciones.repository;

import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {

	List<Direccion> findByUsuarioIdOrderByPrincipalDescIdAsc(Long usuarioId);

	Optional<Direccion> findByIdAndUsuarioId(Long id, Long usuarioId);

	Optional<Direccion> findByUsuarioIdAndPrincipalTrue(Long usuarioId);

	Optional<Direccion> findFirstByUsuarioIdOrderById(Long usuarioId);

	boolean existsByUsuarioId(Long usuarioId);

	boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

	boolean existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Long usuarioId, String nombre, Long id);

}
