package com.juanfedevmaster.app.pideya.compartido.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
		info = @Info(
				title = "PideYa API",
				version = "${spring.application.version}",
				description = "API de domicilios de comida: pedidos, pagos simulados y seguimiento en el mapa."),
		security = @SecurityRequirement(name = OpenApiConfig.SESION))
@SecurityScheme(
		name = OpenApiConfig.SESION,
		type = SecuritySchemeType.APIKEY,
		in = SecuritySchemeIn.COOKIE,
		paramName = "JSESSIONID",
		description = "Cookie de sesión. El navegador la envía sola después de iniciar sesión.")
public class OpenApiConfig {

	static final String SESION = "sesion";

}
