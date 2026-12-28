package com.juanfedevmaster.app.pideya.compartido.config;

import com.juanfedevmaster.app.pideya.acceso.controller.ActividadSesionFilter;
import com.juanfedevmaster.app.pideya.acceso.controller.SesionVigenteFilter;
import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import com.juanfedevmaster.app.pideya.compartido.error.ErroresSeguridadHandler;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
public class SeguridadConfig {

	private static final String[] RUTAS_SWAGGER = {
			"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
	};

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository securityContextRepository,
			ErroresSeguridadHandler erroresSeguridadHandler, UsuarioService usuarioService, Clock reloj,
			@Value("${server.servlet.session.timeout}") Duration expiracion) throws Exception {
		return http
				.authorizeHttpRequests(rutas -> rutas
						// Sin esto, un error interno se convierte en 401 o 403 al pasar por /error
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						// Así termina una respuesta SSE. La petición ya se autorizó al entrar
						.dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
						.requestMatchers(HttpMethod.GET, "/api/salud").permitAll()
						.requestMatchers(HttpMethod.GET, RUTAS_SWAGGER).permitAll()
						.requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/sesiones", "/api/recuperaciones",
								"/api/restablecimientos").permitAll()
						.requestMatchers("/api/sesiones/actual", "/api/perfiles/actual", "/api/perfiles/actual/contrasena")
						.authenticated()
						.requestMatchers("/api/notificaciones/**")
						.hasAnyRole(Rol.CLIENTE.name(), Rol.RESTAURANTE.name())
						.requestMatchers("/api/cliente/**").hasRole(Rol.CLIENTE.name())
						.requestMatchers("/api/restaurante/**").hasRole(Rol.RESTAURANTE.name())
						.requestMatchers("/api/administracion/**").hasRole(Rol.ADMINISTRADOR.name())
						.anyRequest().denyAll())
				// Entrega el token en la cookie XSRF-TOKEN y lo espera en la cabecera X-XSRF-TOKEN
				.csrf(CsrfConfigurer::spa)
				.securityContext(contexto -> contexto.securityContextRepository(securityContextRepository))
				// Un visitante no recibe cookie de sesión: así, una cookie no válida siempre es una sesión expirada
				.requestCache(cache -> cache.requestCache(new NullRequestCache()))
				.logout(LogoutConfigurer::disable)
				.addFilterAfter(new SesionVigenteFilter(usuarioService), SecurityContextHolderFilter.class)
				.addFilterAfter(new ActividadSesionFilter(expiracion, reloj), SesionVigenteFilter.class)
				.exceptionHandling(errores -> errores
						.authenticationEntryPoint(erroresSeguridadHandler)
						.accessDeniedHandler(erroresSeguridadHandler))
				.build();
	}

	@Bean
	SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
		return configuracion.getAuthenticationManager();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		// BCrypt solo admite 72 bytes, y una contraseña de 72 caracteres con tildes los supera
		return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
	}

}
