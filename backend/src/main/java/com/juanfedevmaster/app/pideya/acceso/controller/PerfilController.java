package com.juanfedevmaster.app.pideya.acceso.controller;

import com.juanfedevmaster.app.pideya.acceso.dto.CambioContrasenaRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.PerfilRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.UsuarioResponse;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/perfiles/actual")
@Tag(name = "Perfil", description = "Datos del usuario con sesión iniciada")
public class PerfilController {

	private final UsuarioService usuarioService;

	private final SesionHttp sesionHttp;

	public PerfilController(UsuarioService usuarioService, SesionHttp sesionHttp) {
		this.usuarioService = usuarioService;
		this.sesionHttp = sesionHttp;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta el perfil", description = "Datos del usuario con la sesión iniciada.")
	@ApiResponse(responseCode = "200", description = "Datos del perfil")
	@ApiResponse(responseCode = "401", description = "No hay sesión",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public UsuarioResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return usuarioService.consultar(usuario.getId());
	}

	@PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Edita el perfil", description = "Solo cambia el nombre del usuario con la sesión iniciada.")
	@ApiResponse(responseCode = "200", description = "Los datos fueron guardados")
	@ApiResponse(responseCode = "400", description = "El nombre no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "401", description = "No hay sesión",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403", description = "Falta el token CSRF o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public UsuarioResponse editar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody PerfilRequest perfil) {
		return usuarioService.cambiarNombre(usuario.getId(), perfil.nombre());
	}

	@PutMapping("/contrasena")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Cambia la contraseña",
			description = "Conserva la sesión actual y cierra las demás del usuario.")
	@ApiResponse(responseCode = "204", description = "La contraseña fue cambiada")
	@ApiResponse(responseCode = "400", description = "La contraseña actual no es correcta o la nueva no es válida",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "401", description = "No hay sesión",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403", description = "Falta el token CSRF o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void cambiarContrasena(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody CambioContrasenaRequest cambio, HttpServletRequest request,
			HttpServletResponse response) {
		UsuarioAutenticado actualizado = usuarioService.cambiarContrasena(usuario.getId(), cambio);
		actualizado.eraseCredentials();
		sesionHttp.abrir(UsernamePasswordAuthenticationToken.authenticated(actualizado, null,
				actualizado.getAuthorities()), request, response);
	}

}
