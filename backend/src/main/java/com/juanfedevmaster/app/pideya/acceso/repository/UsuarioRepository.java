package com.juanfedevmaster.app.pideya.acceso.repository;

import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	/** Incluye las mayúsculas y la Ñ: según la configuración de la base, lower() no convierte las letras con marcas. */
	String SIN_TILDES = "'áàäâéèëêíìïîóòöôúùüûÁÀÄÂÉÈËÊÍÌÏÎÓÒÖÔÚÙÜÛÑ', 'aaaaeeeeiiiioooouuuuaaaaeeeeiiiioooouuuuñ'";

	String FILTRO = """
			FROM usuarios
			WHERE (position(:texto IN lower(translate(nombre, 'áàäâéèëêíìïîóòöôúùüûÁÀÄÂÉÈËÊÍÌÏÎÓÒÖÔÚÙÜÛÑ', 'aaaaeeeeiiiioooouuuuaaaaeeeeiiiioooouuuuñ'))) > 0
				OR position(:texto IN lower(translate(correo, 'áàäâéèëêíìïîóòöôúùüûÁÀÄÂÉÈËÊÍÌÏÎÓÒÖÔÚÙÜÛÑ', 'aaaaeeeeiiiioooouuuuaaaaeeeeiiiioooouuuuñ'))) > 0)
			AND (CAST(:rol AS varchar) IS NULL OR rol = :rol)
			AND (CAST(:bloqueado AS boolean) IS NULL OR bloqueado = :bloqueado)""";

	Optional<Usuario> findByCorreo(String correo);

	/** El texto llega en minúsculas y sin tildes. */
	@Query(value = "SELECT * " + FILTRO + " ORDER BY lower(translate(nombre, " + SIN_TILDES + ")), id",
			countQuery = "SELECT count(*) " + FILTRO, nativeQuery = true)
	Page<Usuario> buscar(String texto, String rol, Boolean bloqueado, Pageable pagina);

	/** FOR UPDATE: espera a los pagos en curso y detiene los nuevos hasta que termine la transacción. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Usuario> findConBloqueoById(Long id);

	/** FOR SHARE: varias transacciones lo tienen a la vez, y ninguna mientras se bloquea la cuenta. */
	@Lock(LockModeType.PESSIMISTIC_READ)
	Optional<Usuario> findCompartidoById(Long id);

	boolean existsByIdAndBloqueadoTrue(Long id);

	@Query("SELECT u.id FROM Usuario u WHERE u.bloqueado")
	Set<Long> idsBloqueados();

}
