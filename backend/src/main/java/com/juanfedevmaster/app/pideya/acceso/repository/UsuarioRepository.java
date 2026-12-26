package com.juanfedevmaster.app.pideya.acceso.repository;

import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByCorreo(String correo);

}
