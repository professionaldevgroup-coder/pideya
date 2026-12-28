package com.juanfedevmaster.app.pideya.pedidos.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRestauranteResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidosRestauranteResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.RechazoRequest;
import com.juanfedevmaster.app.pideya.pedidos.service.DespachoService;
import com.juanfedevmaster.app.pideya.pedidos.service.PedidoRestauranteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/restaurante/pedidos")
@Tag(name = "Pedidos del restaurante", description = "Consultar y atender los pedidos pagados del restaurante con sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class PedidoRestauranteController {

	private final PedidoRestauranteService pedidoRestauranteService;

	private final DespachoService despachoService;

	public PedidoRestauranteController(PedidoRestauranteService pedidoRestauranteService,
			DespachoService despachoService) {
		this.pedidoRestauranteService = pedidoRestauranteService;
		this.despachoService = despachoService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Listar mis pedidos",
			description = "Nunca incluye los que no se han pagado, ni los que se cancelaron sin pagar.")
	@ApiResponse(responseCode = "200", description = "Pedidos por atender y terminados")
	@ApiResponse(responseCode = "404", description = "La cuenta no tiene un restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidosRestauranteResponse listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return pedidoRestauranteService.listar(usuario.getId());
	}

	@GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consultar un pedido", description = "Con sus productos, notas y las acciones que admite.")
	@ApiResponse(responseCode = "200", description = "Pedido")
	@ApiResponse(responseCode = "404", description = "El pedido no existe, no se ha pagado o es de otro restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoRestauranteResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return pedidoRestauranteService.consultar(usuario.getId(), id);
	}

	@PostMapping(path = "/{id}/aceptaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Aceptar un pedido", description = "Solo si está pagado y no se ha cumplido el tiempo para responder.")
	@ApiResponse(responseCode = "200", description = "Pedido aceptado")
	@ApiResponse(responseCode = "404", description = "El pedido no existe, no se ha pagado o es de otro restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no está pagado o se agotó el tiempo. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoRestauranteResponse aceptar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return pedidoRestauranteService.aceptar(usuario.getId(), id);
	}

	@PostMapping(path = "/{id}/rechazos", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Rechazar un pedido", description = "Lo cancela, reembolsa el total y devuelve el cupón. El cliente ve el motivo.")
	@ApiResponse(responseCode = "200", description = "Pedido cancelado")
	@ApiResponse(responseCode = "400", description = "Falta el motivo o supera los 200 caracteres",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El pedido no existe, no se ha pagado o es de otro restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no está pagado o se agotó el tiempo. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "La pasarela no respondió. El pedido no se rechazó",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoRestauranteResponse rechazar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id, @Valid @RequestBody RechazoRequest datos) {
		return pedidoRestauranteService.rechazar(usuario.getId(), id, datos.motivo());
	}

	@PostMapping(path = "/{id}/preparaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Empezar a preparar un pedido", description = "Desde este momento el cliente no lo puede cancelar.")
	@ApiResponse(responseCode = "200", description = "Pedido en preparación")
	@ApiResponse(responseCode = "404", description = "El pedido no existe, no se ha pagado o es de otro restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no está aceptado. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoRestauranteResponse preparar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return pedidoRestauranteService.preparar(usuario.getId(), id);
	}

	@PostMapping(path = "/{id}/despachos", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Despachar un pedido", description = "La moto sale hacia el cliente, y el pedido queda entregado solo cuando llega.")
	@ApiResponse(responseCode = "200", description = "Pedido en camino")
	@ApiResponse(responseCode = "404", description = "El pedido no existe, no se ha pagado o es de otro restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido no está en preparación. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoRestauranteResponse despachar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return despachoService.despachar(usuario.getId(), id);
	}

}
