package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.dto.InicioSesionRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class SesionService {

	private final AuthenticationManager authenticationManager;

	public SesionService(AuthenticationManager authenticationManager) {
		this.authenticationManager = authenticationManager;
	}

	public Authentication autenticar(InicioSesionRequest inicio) {
		return authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(inicio.correo(), inicio.contrasena()));
	}

}
