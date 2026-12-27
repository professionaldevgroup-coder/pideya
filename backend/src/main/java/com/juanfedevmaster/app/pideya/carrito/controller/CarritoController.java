package com.juanfedevmaster.app.pideya.carrito.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.carrito.dto.AceptacionPrecioRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.AgregarProductoRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.CarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.LineaRequest;
import com.juanfedevmaster.app.pideya.carrito.service.CarritoService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cliente/carritos/actual")
@Tag(name = "Carrito", description = "El carrito del cliente con la sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class CarritoController {

	private final CarritoService carritoService;

	public CarritoController(CarritoService carritoService) {
		this.carritoService = carritoService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "El carrito del cliente")
	@ApiResponse(responseCode = "200", description = "Carrito. Sin líneas si está vacío")
	public CarritoResponse consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return carritoService.consultar(usuario.getId());
	}

	@PostMapping(path = "/lineas", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Agregar un producto")
	@ApiResponse(responseCode = "200", description = "Carrito actualizado")
	@ApiResponse(responseCode = "400", description = "Datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El producto o la dirección no existen",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "No disponible, sin cobertura, de otro restaurante o supera 50 unidades",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CarritoResponse agregar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody AgregarProductoRequest datos) {
		return carritoService.agregar(usuario.getId(), datos);
	}

	@PutMapping(path = "/lineas/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Cambiar la cantidad y la nota de una línea")
	@ApiResponse(responseCode = "200", description = "Carrito actualizado")
	@ApiResponse(responseCode = "400", description = "Datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La línea no está en el carrito del cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El producto no está disponible o supera 50 unidades",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CarritoResponse cambiarLinea(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id, @Valid @RequestBody LineaRequest datos) {
		return carritoService.cambiarLinea(usuario.getId(), id, datos);
	}

	@PostMapping(path = "/lineas/{id}/aceptacion-precio", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Aceptar el precio nuevo de una línea")
	@ApiResponse(responseCode = "200", description = "Carrito actualizado")
	@ApiResponse(responseCode = "400", description = "Falta el precio",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La línea no está en el carrito del cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El precio volvió a cambiar o el producto no está disponible",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CarritoResponse aceptarPrecio(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id, @Valid @RequestBody AceptacionPrecioRequest datos) {
		return carritoService.aceptarPrecio(usuario.getId(), id, datos);
	}

	@DeleteMapping(path = "/lineas/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Quitar una línea")
	@ApiResponse(responseCode = "200", description = "Carrito actualizado")
	@ApiResponse(responseCode = "404", description = "La línea no está en el carrito del cliente",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CarritoResponse quitarLinea(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return carritoService.quitarLinea(usuario.getId(), id);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Vaciar el carrito")
	@ApiResponse(responseCode = "204", description = "Carrito vacío")
	public void vaciar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		carritoService.vaciar(usuario.getId());
	}

}
