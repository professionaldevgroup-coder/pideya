package com.juanfedevmaster.app.pideya.carrito.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.carrito.dto.AplicarCuponRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.ResumenResponse;
import com.juanfedevmaster.app.pideya.carrito.service.ResumenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cliente/carritos/actual")
@Tag(name = "Resumen del pedido", description = "Costos, cupón y tiempo estimado del carrito del cliente")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class ResumenController {

	private final ResumenService resumenService;

	public ResumenController(ResumenService resumenService) {
		this.resumenService = resumenService;
	}

	@GetMapping(path = "/resumen", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Resumen del pedido",
			description = "Calcula de nuevo la cobertura, el envío, el descuento, el total y el tiempo en cada consulta.")
	@ApiResponse(responseCode = "200", description = "Resumen. Sin líneas si el carrito está vacío")
	@ApiResponse(responseCode = "400", description = "Falta la dirección o no es válida",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La dirección no existe o es de otro cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ResumenResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@RequestParam Long direccionId) {
		return resumenService.consultar(usuario.getId(), direccionId);
	}

	@PutMapping("/cupon")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Aplicar un cupón", description = "Reemplaza al anterior. No gasta ni reserva el cupón.")
	@ApiResponse(responseCode = "204", description = "Cupón aplicado")
	@ApiResponse(responseCode = "400", description = "Falta el código",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El cupón no se puede usar. El detalle dice el motivo",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void aplicarCupon(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody AplicarCuponRequest datos) {
		resumenService.aplicarCupon(usuario.getId(), datos);
	}

	@DeleteMapping("/cupon")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Quitar el cupón")
	@ApiResponse(responseCode = "204", description = "Sin cupón")
	public void quitarCupon(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		resumenService.quitarCupon(usuario.getId());
	}

}
