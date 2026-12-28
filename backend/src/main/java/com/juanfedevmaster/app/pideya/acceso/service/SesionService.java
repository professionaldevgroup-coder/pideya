package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.dto.InicioSesionRequest;
import com.juanfedevmaster.app.pideya.compartido.error.CuentaBloqueadaException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class SesionService {

	private final AuthenticationManager authenticationManager;

	private final UsuarioService usuarioService;

	public SesionService(AuthenticationManager authenticationManager, UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
		this.authenticationManager = authenticationManager;
	}

	public Authentication autenticar(InicioSesionRequest inicio) {
		Authentication autenticacion = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(inicio.correo(), inicio.contrasena()));
		// Después de validar la contraseña: solo quien la sabe se entera de que la cuenta está bloqueada
		if (usuarioService.estaBloqueado(((UsuarioAutenticado) autenticacion.getPrincipal()).getId())) {
			throw new CuentaBloqueadaException();
		}
		return autenticacion;
	}

}
