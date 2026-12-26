package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.domain.TokenRecuperacion;
import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import com.juanfedevmaster.app.pideya.acceso.repository.TokenRecuperacionRepository;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.notificaciones.service.CorreoService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperacionService {

	private static final Logger LOG = LoggerFactory.getLogger(RecuperacionService.class);

	private final TokenRecuperacionRepository tokenRepository;

	private final UsuarioService usuarioService;

	private final CorreoService correoService;

	private final Clock reloj;

	private final Duration vigencia;

	private final String urlFrontend;

	private final SecureRandom aleatorio = new SecureRandom();

	public RecuperacionService(TokenRecuperacionRepository tokenRepository, UsuarioService usuarioService,
			CorreoService correoService, Clock reloj,
			@Value("${pideya.recuperacion.vigencia}") Duration vigencia,
			@Value("${pideya.frontend.url}") String urlFrontend) {
		this.tokenRepository = tokenRepository;
		this.usuarioService = usuarioService;
		this.correoService = correoService;
		this.reloj = reloj;
		this.vigencia = vigencia;
		this.urlFrontend = urlFrontend;
	}

	/** No informa si el correo existe, ni siquiera cuando algo falla después de encontrarlo. */
	public void solicitar(String correo) {
		usuarioService.buscarPorCorreo(correo).ifPresent(usuario -> {
			try {
				enviarEnlace(usuario);
			} catch (RuntimeException e) {
				LOG.error("No se pudo enviar el enlace de recuperación", e);
			}
		});
	}

	@Transactional
	public void restablecer(String token, String contrasena) {
		String hash = hash(token);
		Long usuarioId = tokenRepository.findByTokenHash(hash)
				.map(TokenRecuperacion::getUsuarioId)
				.orElseThrow(this::enlaceNoValido);
		if (tokenRepository.consumir(hash, Instant.now(reloj)) == 0) {
			throw enlaceNoValido();
		}
		usuarioService.restablecerContrasena(usuarioId, contrasena);
	}

	private void enviarEnlace(Usuario usuario) {
		byte[] bytes = new byte[32];
		aleatorio.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		// El usuario es la llave: una solicitud nueva reemplaza la anterior
		tokenRepository.save(new TokenRecuperacion(usuario.getId(), hash(token), Instant.now(reloj).plus(vigencia)));
		correoService.enviar(usuario.getCorreo(), "Recupera tu contraseña de PideYa",
				"Crea una contraseña nueva en este enlace:%n%s/restablecer-contrasena?token=%s"
						.formatted(urlFrontend, token));
	}

	private DatoInvalidoException enlaceNoValido() {
		return new DatoInvalidoException("token", "El enlace no es válido o ya venció. Solicita uno nuevo.");
	}

	private String hash(String token) {
		try {
			byte[] resumen = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(resumen);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

}
