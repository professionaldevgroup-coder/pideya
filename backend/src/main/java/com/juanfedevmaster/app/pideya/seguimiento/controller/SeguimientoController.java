package com.juanfedevmaster.app.pideya.seguimiento.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.seguimiento.dto.InicioSeguimientoResponse;
import com.juanfedevmaster.app.pideya.seguimiento.dto.PosicionResponse;
import com.juanfedevmaster.app.pideya.seguimiento.service.SeguimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping(path = "/api/cliente/pedidos")
@Tag(name = "Seguimiento", description = "La moto de los pedidos propios, en vivo")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class SeguimientoController {

	private final SeguimientoService seguimientoService;

	private final ConexionesSeguimiento conexionesSeguimiento;

	public SeguimientoController(SeguimientoService seguimientoService, ConexionesSeguimiento conexionesSeguimiento) {
		this.seguimientoService = seguimientoService;
		this.conexionesSeguimiento = conexionesSeguimiento;
	}

	@GetMapping(path = "/{id}/seguimientos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	@Operation(summary = "Seguir un pedido en camino",
			description = "Conexión SSE. Envía un evento inicio con la ruta, y eventos posicion cada 2 segundos. "
					+ "Se cierra después de enviar el estado ENTREGADO.")
	@ApiResponse(responseCode = "200", description = "Eventos inicio y posicion, con datos en JSON",
			content = @Content(mediaType = MediaType.TEXT_EVENT_STREAM_VALUE,
					schema = @Schema(oneOf = {InicioSeguimientoResponse.class, PosicionResponse.class})))
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no ha salido del restaurante. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public SseEmitter seguir(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		return conexionesSeguimiento.abrir(usuario, seguimientoService.consultar(usuario.getId(), id));
	}

}
