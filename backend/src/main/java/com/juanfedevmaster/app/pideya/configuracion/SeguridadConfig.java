package com.juanfedevmaster.app.pideya.configuracion;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SeguridadConfig {

	private static final String[] RUTAS_SWAGGER = {
			"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
	};

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(rutas -> rutas
						// Sin esto, un 403 por CSRF se convierte en 401 al pasar por /error
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers(HttpMethod.GET, "/api/salud").permitAll()
						.requestMatchers(HttpMethod.GET, RUTAS_SWAGGER).permitAll()
						.anyRequest().authenticated())
				// Entrega el token en la cookie XSRF-TOKEN y lo espera en la cabecera X-XSRF-TOKEN
				.csrf(CsrfConfigurer::spa)
				.exceptionHandling(errores -> errores
						.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.build();
	}

}
