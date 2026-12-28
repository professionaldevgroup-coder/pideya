package com.juanfedevmaster.app.pideya.pedidos.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.carrito.dto.RepeticionResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.CancelacionRequest;
import com.juanfedevmaster.app.pideya.pedidos.dto.MisPedidosResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.PagoRequest;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoRequest;
import com.juanfedevmaster.app.pideya.pedidos.dto.PedidoResponse;
import com.juanfedevmaster.app.pideya.pedidos.dto.RepeticionRequest;
import com.juanfedevmaster.app.pideya.pedidos.service.CompraService;
import com.juanfedevmaster.app.pideya.pedidos.service.PedidoService;
import com.juanfedevmaster.app.pideya.pedidos.service.RepeticionService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/cliente/pedidos")
@Tag(name = "Pedidos del cliente", description = "Crear, pagar, consultar y cancelar los pedidos propios")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class PedidoController {

	private final CompraService compraService;

	private final PedidoService pedidoService;

	private final RepeticionService repeticionService;

	public PedidoController(CompraService compraService, PedidoService pedidoService,
			RepeticionService repeticionService) {
		this.compraService = compraService;
		this.pedidoService = pedidoService;
		this.repeticionService = repeticionService;
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Continuar al pago",
			description = "Copia el carrito a un pedido sin pagar. Si el cliente ya tenía uno, lo actualiza.")
	@ApiResponse(responseCode = "200", description = "Pedido sin pagar")
	@ApiResponse(responseCode = "400", description = "Faltan datos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La dirección no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El carrito no se puede pedir, no hay cobertura o el total cambió. El detalle dice el motivo",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "No se pudo verificar la cobertura",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoResponse continuar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody PedidoRequest datos) {
		return compraService.continuar(usuario.getId(), datos);
	}

	@PostMapping(path = "/{id}/pagos", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Pagar un pedido",
			description = "Valida todo otra vez y cobra. Si el pedido ya estaba pagado, lo devuelve sin cobrar de nuevo. "
					+ "Tarjetas de prueba: 4000 0000 0000 0002 rechazada, 4000 0000 0000 9995 sin fondos y "
					+ "4000 0000 0000 0408 sin respuesta. Las demás se aprueban.")
	@ApiResponse(responseCode = "200", description = "Pedido pagado")
	@ApiResponse(responseCode = "400", description = "Los datos de la tarjeta no son válidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "402", description = "La pasarela rechazó el pago. Se puede reintentar",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido cambió, está cancelado o ya no se puede pedir. No se cobró",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "La pasarela no respondió o no se pudo verificar la cobertura. No se cobró",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoResponse pagar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody PagoRequest datos) {
		return compraService.pagar(usuario.getId(), id, datos);
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Mis pedidos",
			description = "De 10 en 10. Primero los que están en curso y después los terminados.")
	@ApiResponse(responseCode = "200", description = "Página de pedidos. Vacía si es mayor que la última")
	@ApiResponse(responseCode = "400", description = "La página no es un número mayor que cero",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public MisPedidosResponse listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@RequestParam(defaultValue = "1") int pagina) {
		return pedidoService.listar(usuario.getId(), pagina);
	}

	@PostMapping(path = "/{id}/repeticiones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Repetir un pedido",
			description = "Reemplaza el carrito con los productos disponibles de un pedido entregado o cancelado, "
					+ "a precios actuales y sin cupón. No crea un pedido ni cobra.")
	@ApiResponse(responseCode = "200", description = "Carrito reemplazado. Dice qué faltó y qué cambió de precio")
	@ApiResponse(responseCode = "400", description = "Falta la dirección",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El pedido o la dirección no existen o son de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409",
			description = "El pedido no ha terminado, restaurante suspendido, nada disponible, sin cobertura o "
					+ "el carrito tiene productos y falta confirmar. El carrito no cambia",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public RepeticionResponse repetir(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody RepeticionRequest datos) {
		return repeticionService.repetir(usuario.getId(), id, datos);
	}

	@GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consultar un pedido", description = "Incluye sus cambios de estado, sus intentos de pago, quién lo canceló y el reembolso.")
	@ApiResponse(responseCode = "200", description = "Pedido")
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		return pedidoService.consultar(usuario.getId(), id);
	}

	@PostMapping(path = "/{id}/cancelaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Cancelar un pedido",
			description = "Antes de la preparación. Si estaba pagado, reembolsa el total y devuelve el cupón.")
	@ApiResponse(responseCode = "200", description = "Pedido cancelado")
	@ApiResponse(responseCode = "400", description = "Falta el estado que vio el cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El pedido no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El pedido cambió o ya no se puede cancelar. Incluye estadoActual",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "La pasarela no respondió. El pedido no se canceló",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public PedidoResponse cancelar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody CancelacionRequest datos) {
		return pedidoService.cancelar(usuario.getId(), id, datos.estado());
	}

}
