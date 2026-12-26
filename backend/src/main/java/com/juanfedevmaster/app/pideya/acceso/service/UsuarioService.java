package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import com.juanfedevmaster.app.pideya.acceso.dto.CambioContrasenaRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.RegistroRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.UsuarioResponse;
import com.juanfedevmaster.app.pideya.acceso.repository.TokenRecuperacionRepository;
import com.juanfedevmaster.app.pideya.acceso.repository.UsuarioRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	private final PasswordEncoder passwordEncoder;

	private final TokenRecuperacionRepository tokenRepository;

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
			TokenRecuperacionRepository tokenRepository) {
		this.tokenRepository = tokenRepository;
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public UsuarioResponse registrarCliente(RegistroRequest registro) {
		String correo = normalizar(registro.correo());
		if (usuarioRepository.findByCorreo(correo).isPresent()) {
			throw correoRegistrado();
		}
		String hash = passwordEncoder.encode(registro.contrasena());
		try {
			Usuario usuario = usuarioRepository.save(
					new Usuario(registro.nombre().strip(), correo, hash, Rol.CLIENTE));
			return respuesta(usuario);
		} catch (DataIntegrityViolationException e) {
			// Otro registro con el mismo correo terminó entre la consulta y el guardado
			throw correoRegistrado();
		}
	}

	public UsuarioResponse consultar(Long id) {
		return respuesta(buscar(id));
	}

	@Transactional
	public UsuarioResponse cambiarNombre(Long id, String nombre) {
		Usuario usuario = buscar(id);
		usuario.cambiarNombre(nombre.strip());
		return respuesta(usuario);
	}

	@Transactional
	public UsuarioAutenticado cambiarContrasena(Long id, CambioContrasenaRequest cambio) {
		Usuario usuario = buscar(id);
		if (!passwordEncoder.matches(cambio.contrasenaActual(), usuario.getContrasenaHash())) {
			throw new DatoInvalidoException("contrasenaActual", "La contraseña actual no es correcta");
		}
		usuario.cambiarContrasena(passwordEncoder.encode(cambio.contrasenaNueva()));
		tokenRepository.borrarDeUsuario(id);
		return new UsuarioAutenticado(usuario);
	}

	@Transactional
	public void restablecerContrasena(Long id, String contrasena) {
		buscar(id).cambiarContrasena(passwordEncoder.encode(contrasena));
	}

	public Optional<Usuario> buscarPorCorreo(String correo) {
		return usuarioRepository.findByCorreo(normalizar(correo));
	}

	/** Falso si la contraseña cambió después de iniciar esta sesión. */
	public boolean sigueVigente(UsuarioAutenticado sesion) {
		return usuarioRepository.findById(sesion.getId())
				.map(usuario -> usuario.getVersionContrasena() == sesion.getVersionContrasena())
				.orElse(false);
	}

	@Override
	public UsuarioAutenticado loadUserByUsername(String correo) {
		return usuarioRepository.findByCorreo(normalizar(correo))
				.map(UsuarioAutenticado::new)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}

	private Usuario buscar(Long id) {
		return usuarioRepository.findById(id).orElseThrow();
	}

	private UsuarioResponse respuesta(Usuario usuario) {
		return new UsuarioResponse(usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
	}

	private ConflictoException correoRegistrado() {
		return new ConflictoException("correo", "Ya existe una cuenta con este correo");
	}

	private String normalizar(String correo) {
		return correo.strip().toLowerCase(Locale.ROOT);
	}

}
