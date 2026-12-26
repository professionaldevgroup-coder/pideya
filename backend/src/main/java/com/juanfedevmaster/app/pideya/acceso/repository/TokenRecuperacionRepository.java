package com.juanfedevmaster.app.pideya.acceso.repository;

import com.juanfedevmaster.app.pideya.acceso.domain.TokenRecuperacion;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Long> {

	Optional<TokenRecuperacion> findByTokenHash(String tokenHash);

	/** Devuelve 1 solo a quien borra el token vigente, aunque dos peticiones lo usen a la vez. */
	@Modifying
	@Query("delete from TokenRecuperacion t where t.tokenHash = :tokenHash and t.venceEn > :ahora")
	int consumir(String tokenHash, Instant ahora);

	@Modifying
	@Query("delete from TokenRecuperacion t where t.usuarioId = :usuarioId")
	void borrarDeUsuario(Long usuarioId);

}
