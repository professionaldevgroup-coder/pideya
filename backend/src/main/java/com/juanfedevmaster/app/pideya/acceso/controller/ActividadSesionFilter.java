package com.juanfedevmaster.app.pideya.acceso.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Cierra la sesión cuando pasa el plazo sin actividad del usuario. El contenedor no basta: para él, la consulta
 * automática del contador de notificaciones también renueva la sesión.
 */
public class ActividadSesionFilter extends OncePerRequestFilter {

	private static final String ULTIMA_ACTIVIDAD = "ultimaActividad";

	private static final String CONSULTA_DEL_CONTADOR = "/api/notificaciones/no-leidas";

	private final Duration plazo;

	private final Clock reloj;

	public ActividadSesionFilter(Duration plazo, Clock reloj) {
		this.plazo = plazo;
		this.reloj = reloj;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
			throws ServletException, IOException {
		HttpSession sesion = request.getSession(false);
		if (sesion != null) {
			Instant ahora = reloj.instant();
			Instant ultima = (Instant) sesion.getAttribute(ULTIMA_ACTIVIDAD);
			if (ultima != null && !ahora.isBefore(ultima.plus(plazo))) {
				sesion.invalidate();
				SecurityContextHolder.clearContext();
			} else if (ultima == null || !esDelContador(request)) {
				sesion.setAttribute(ULTIMA_ACTIVIDAD, ahora);
			}
		}
		cadena.doFilter(request, response);
	}

	private boolean esDelContador(HttpServletRequest request) {
		return "GET".equals(request.getMethod())
				&& request.getRequestURI().equals(request.getContextPath() + CONSULTA_DEL_CONTADOR);
	}

}
