package com.juanfedevmaster.app.pideya.acceso.controller;

import com.juanfedevmaster.app.pideya.acceso.dto.InicioSesionRequest;
import com.juanfedevmaster.app.pideya.acceso.dto.UsuarioResponse;
import com.juanfedevmaster.app.pideya.acceso.service.SesionService;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sesiones")
@Tag(name = "Sesiones", description = "Inicio, consulta y cierre de sesión")
public class SesionController {

	private final SesionService sesionService;

	private final SesionHttp sesionHttp;

	private final UsuarioService usuarioService;

	public SesionController(SesionService sesionService, SesionHttp sesionHttp, UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
		this.sesionService = sesionService;
		this.sesionHttp = sesionHttp;
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@SecurityRequirements
	@Operation(summary = "Inicia sesión", description = "Entrega la sesión en una cookie HttpOnly. No requiere sesión.")
	@ApiResponse(responseCode = "200", description = "La sesión fue iniciada")
	@ApiResponse(responseCode = "400", description = "Falta el correo o la contraseña",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403",
			description = "La contraseña es correcta pero la cuenta está bloqueada, o el token CSRF no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "No se pudieron validar las credenciales porque la base de datos no está disponible",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public UsuarioResponse iniciar(@Valid @RequestBody InicioSesionRequest inicio, HttpServletRequest request,
			HttpServletResponse response) {
		Authentication autenticacion = sesionService.autenticar(inicio);
		sesionHttp.abrir(autenticacion, request, response);
		return respuesta((UsuarioAutenticado) autenticacion.getPrincipal());
	}

	@GetMapping(path = "/actual", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta la sesión actual", description = "Devuelve el usuario que tiene la sesión iniciada.")
	@ApiResponse(responseCode = "200", description = "Usuario con la sesión iniciada")
	@ApiResponse(responseCode = "401",
			description = "No hay sesión. El campo sesionExpirada indica si la que se envió ya no es válida",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public UsuarioResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return usuarioService.consultar(usuario.getId());
	}

	@DeleteMapping("/actual")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Cierra la sesión actual", description = "La cookie de la sesión deja de ser válida.")
	@ApiResponse(responseCode = "204", description = "La sesión fue cerrada")
	@ApiResponse(responseCode = "401", description = "No hay sesión",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "403", description = "Falta el token CSRF o no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void cerrar(HttpServletRequest request, HttpServletResponse response, Authentication autenticacion) {
		sesionHttp.cerrar(autenticacion, request, response);
	}

	private UsuarioResponse respuesta(UsuarioAutenticado usuario) {
		return new UsuarioResponse(usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
	}

}
