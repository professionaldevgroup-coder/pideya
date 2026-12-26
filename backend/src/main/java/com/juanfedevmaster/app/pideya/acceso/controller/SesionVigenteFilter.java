package com.juanfedevmaster.app.pideya.acceso.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Cierra las sesiones iniciadas antes del último cambio de contraseña. */
public class SesionVigenteFilter extends OncePerRequestFilter {

	private final UsuarioService usuarioService;

	public SesionVigenteFilter(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
			throws ServletException, IOException {
		Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
		if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario
				&& !usuarioService.sigueVigente(usuario)) {
			HttpSession sesion = request.getSession(false);
			if (sesion != null) {
				sesion.invalidate();
			}
			SecurityContextHolder.clearContext();
		}
		cadena.doFilter(request, response);
	}

}
