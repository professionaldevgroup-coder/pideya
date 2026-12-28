package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import com.juanfedevmaster.app.pideya.acceso.dto.CambioContrasenaRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.CuentaDto;
import com.juanfedevmaster.app.pideya.acceso.dto.RegistroRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.UsuarioResponse;
import com.juanfedevmaster.app.pideya.acceso.repository.TokenRecuperacionRepository;
import com.juanfedevmaster.app.pideya.acceso.repository.UsuarioRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import java.text.Normalizer;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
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
		return respuesta(crear(registro.nombre(), registro.correo(), registro.contrasena(), Rol.CLIENTE));
	}

	/** Devuelve el identificador de la cuenta creada. */
	public Long registrarRestaurante(String nombre, String correo, String contrasena) {
		return crear(nombre, correo, contrasena, Rol.RESTAURANTE).getId();
	}

	public Map<Long, String> correosDe(Collection<Long> ids) {
		return usuarioRepository.findAllById(ids).stream()
				.collect(Collectors.toMap(Usuario::getId, Usuario::getCorreo));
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

	/** Busca en el nombre y el correo, sin distinguir tildes ni mayúsculas. */
	public Page<CuentaDto> buscarCuentas(String texto, Rol rol, Boolean bloqueado, Pageable pagina) {
		return usuarioRepository.buscar(sinTildes(texto), rol == null ? null : rol.name(), bloqueado, pagina)
				.map(this::cuenta);
	}

	/** Con la cuenta retenida: nadie más la bloquea ni le paga hasta que termine la transacción de quien llama. */
	@Transactional(propagation = Propagation.MANDATORY)
	public CuentaDto retenerParaBloquear(Long id) {
		return usuarioRepository.findConBloqueoById(id).map(this::cuenta)
				.orElseThrow(() -> new NoEncontradoException("El usuario no existe"));
	}

	@Transactional
	public CuentaDto cambiarBloqueo(Long id, boolean bloqueado) {
		Usuario usuario = buscar(id);
		if (bloqueado) {
			usuario.bloquear();
		} else {
			usuario.desbloquear();
		}
		return cuenta(usuario);
	}

	/** Falso si la cuenta está bloqueada. La mantiene así hasta que termine la transacción de quien llama. */
	@Transactional(propagation = Propagation.MANDATORY)
	public boolean retenerActiva(Long id) {
		return !usuarioRepository.findCompartidoById(id).orElseThrow().isBloqueado();
	}

	public boolean estaBloqueado(Long id) {
		return usuarioRepository.existsByIdAndBloqueadoTrue(id);
	}

	public Set<Long> idsBloqueados() {
		return usuarioRepository.idsBloqueados();
	}

	public Optional<Usuario> buscarPorCorreo(String correo) {
		return usuarioRepository.findByCorreo(normalizar(correo));
	}

	/** Falso si la contraseña cambió o la cuenta se bloqueó después de iniciar esta sesión. */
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

	private Usuario crear(String nombre, String correo, String contrasena, Rol rol) {
		String normalizado = normalizar(correo);
		if (usuarioRepository.findByCorreo(normalizado).isPresent()) {
			throw correoRegistrado();
		}
		String hash = passwordEncoder.encode(contrasena);
		try {
			return usuarioRepository.save(new Usuario(nombre.strip(), normalizado, hash, rol));
		} catch (DataIntegrityViolationException e) {
			// Otro registro con el mismo correo terminó entre la consulta y el guardado
			throw correoRegistrado();
		}
	}

	private Usuario buscar(Long id) {
		return usuarioRepository.findById(id).orElseThrow();
	}

	private UsuarioResponse respuesta(Usuario usuario) {
		return new UsuarioResponse(usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
	}

	private CuentaDto cuenta(Usuario usuario) {
		return new CuentaDto(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol(),
				usuario.isBloqueado());
	}

	/** La ñ se conserva: no es una tilde. */
	private String sinTildes(String texto) {
		String separado = Normalizer.normalize(texto.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
		return Normalizer.normalize(separado.replaceAll("[\\u0300\\u0301\\u0302\\u0308]", ""), Normalizer.Form.NFC);
	}

	private ConflictoException correoRegistrado() {
		return new ConflictoException("correo", "Ya existe una cuenta con este correo");
	}

	private String normalizar(String correo) {
		return correo.strip().toLowerCase(Locale.ROOT);
	}

}
