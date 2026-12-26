package com.juanfedevmaster.app.pideya.acceso.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/** Guarda y elimina la sesión HTTP y su cookie. */
@Component
class SesionHttp {

	private final SecurityContextRepository securityContextRepository;

	SesionHttp(SecurityContextRepository securityContextRepository) {
		this.securityContextRepository = securityContextRepository;
	}

	void abrir(Authentication autenticacion, HttpServletRequest request, HttpServletResponse response) {
		// Una sesión nueva en cada inicio impide la fijación de sesión
		invalidar(request);
		SecurityContext contexto = SecurityContextHolder.createEmptyContext();
		contexto.setAuthentication(autenticacion);
		SecurityContextHolder.setContext(contexto);
		securityContextRepository.saveContext(contexto, request, response);
	}

	void cerrar(Authentication autenticacion, HttpServletRequest request, HttpServletResponse response) {
		invalidar(request);
		new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, autenticacion);
		SecurityContextHolder.clearContext();
	}

	private void invalidar(HttpServletRequest request) {
		HttpSession sesion = request.getSession(false);
		if (sesion != null) {
			sesion.invalidate();
		}
	}

}
