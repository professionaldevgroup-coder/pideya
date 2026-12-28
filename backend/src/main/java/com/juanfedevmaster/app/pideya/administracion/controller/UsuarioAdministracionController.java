package com.juanfedevmaster.app.pideya.administracion.controller;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.dto.CuentaDto;
import com.juanfedevmaster.app.pideya.administracion.dto.EstadoUsuarioRequest;
import com.juanfedevmaster.app.pideya.administracion.dto.UsuariosResponse;
import com.juanfedevmaster.app.pideya.administracion.service.UsuarioAdministracionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administracion/usuarios")
@Tag(name = "Administración de usuarios", description = "Solo para el administrador")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
		schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
		schema = @Schema(implementation = ProblemDetail.class)))
public class UsuarioAdministracionController {

	private final UsuarioAdministracionService usuarioAdministracionService;

	public UsuarioAdministracionController(UsuarioAdministracionService usuarioAdministracionService) {
		this.usuarioAdministracionService = usuarioAdministracionService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Busca usuarios",
			description = "De 10 en 10, por nombre. El texto se busca en el nombre y el correo, sin distinguir "
					+ "tildes ni mayúsculas.")
	@ApiResponse(responseCode = "200", description = "Usuarios de la página pedida")
	@ApiResponse(responseCode = "400", description = "La página, el rol o el estado no son válidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public UsuariosResponse listar(@RequestParam(defaultValue = "") String texto,
			@RequestParam(required = false) Rol rol, @RequestParam(required = false) Boolean bloqueado,
			@RequestParam(defaultValue = "1") int pagina) {
		return usuarioAdministracionService.listar(texto, rol, bloqueado, pagina);
	}

	@PutMapping(path = "/{id}/estado", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Bloquea o desbloquea una cuenta",
			description = "Al bloquear se cierran sus sesiones en la siguiente petición. Repetir no cambia nada.")
	@ApiResponse(responseCode = "200", description = "La cuenta con su estado")
	@ApiResponse(responseCode = "400", description = "Falta indicar el estado",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El usuario no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409",
			description = "Es un administrador, o un restaurante con pedidos pagados, aceptados o en preparación",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CuentaDto cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoUsuarioRequest estado) {
		return usuarioAdministracionService.cambiarBloqueo(id, estado.bloqueado());
	}

}
