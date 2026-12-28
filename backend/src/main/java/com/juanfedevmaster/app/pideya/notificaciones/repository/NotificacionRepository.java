package com.juanfedevmaster.app.pideya.notificaciones.repository;

import com.juanfedevmaster.app.pideya.notificaciones.domain.Notificacion;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

	Page<Notificacion> findByUsuarioId(Long usuarioId, Pageable pagina);

	long countByUsuarioIdAndLeidaFalse(Long usuarioId);

	Optional<Notificacion> findByIdAndUsuarioId(Long id, Long usuarioId);

	@Modifying
	@Query("UPDATE Notificacion n SET n.leida = true WHERE n.usuarioId = :usuarioId AND n.leida = false")
	void marcarTodasLeidas(Long usuarioId);

}
