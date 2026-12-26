package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import com.juanfedevmaster.app.pideya.acceso.dto.RegistroRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.UsuarioResponse;
import com.juanfedevmaster.app.pideya.acceso.repository.UsuarioRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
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
			return new UsuarioResponse(usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
		} catch (DataIntegrityViolationException e) {
			// Otro registro con el mismo correo terminó entre la consulta y el guardado
			throw correoRegistrado();
		}
	}

	@Override
	public UsuarioAutenticado loadUserByUsername(String correo) {
		return usuarioRepository.findByCorreo(normalizar(correo))
				.map(UsuarioAutenticado::new)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}

	private ConflictoException correoRegistrado() {
		return new ConflictoException("correo", "Ya existe una cuenta con este correo");
	}

	private String normalizar(String correo) {
		return correo.strip().toLowerCase(Locale.ROOT);
	}

}
