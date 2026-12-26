package com.juanfedevmaster.app.pideya.restaurantes.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CategoriaRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CategoriaResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.DisponibilidadRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/restaurante")
@Tag(name = "Mi menú", description = "Categorías y productos del restaurante con sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class MenuController {

	private final MenuService menuService;

	public MenuController(MenuService menuService) {
		this.menuService = menuService;
	}

	@GetMapping(path = "/categorias", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta mi menú", description = "Categorías con sus productos, ordenados por nombre.")
	@ApiResponse(responseCode = "200", description = "Menú del restaurante")
	@ApiResponse(responseCode = "404", description = "La cuenta no tiene un restaurante",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<CategoriaResponse> consultar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return menuService.consultar(usuario.getId());
	}

	@PostMapping(path = "/categorias", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crea una categoría", description = "El nombre no se repite dentro del restaurante.")
	@ApiResponse(responseCode = "201", description = "La categoría fue creada")
	@ApiResponse(responseCode = "400", description = "El nombre no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CategoriaResponse crearCategoria(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody CategoriaRequest categoria) {
		return menuService.crearCategoria(usuario.getId(), categoria);
	}

	@PutMapping("/categorias/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Renombra una categoría", description = "Solo categorías propias.")
	@ApiResponse(responseCode = "204", description = "La categoría fue renombrada")
	@ApiResponse(responseCode = "400", description = "El nombre no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La categoría no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void renombrarCategoria(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody CategoriaRequest categoria) {
		menuService.renombrarCategoria(usuario.getId(), id, categoria);
	}

	@DeleteMapping("/categorias/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Elimina una categoría", description = "Solo si no tiene productos.")
	@ApiResponse(responseCode = "204", description = "La categoría fue eliminada")
	@ApiResponse(responseCode = "404", description = "La categoría no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "La categoría tiene productos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void eliminarCategoria(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		menuService.eliminarCategoria(usuario.getId(), id);
	}

	@PostMapping(path = "/productos", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crea un producto", description = "Queda disponible.")
	@ApiResponse(responseCode = "201", description = "El producto fue creado")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La categoría no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ProductoResponse crearProducto(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody ProductoRequest producto) {
		return menuService.crearProducto(usuario.getId(), producto);
	}

	@PutMapping(path = "/productos/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Edita un producto", description = "No cambia su disponibilidad.")
	@ApiResponse(responseCode = "200", description = "El producto fue guardado")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El producto o la categoría no existen",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ProductoResponse editarProducto(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody ProductoRequest producto) {
		return menuService.editarProducto(usuario.getId(), id, producto);
	}

	@PutMapping(path = "/productos/{id}/disponibilidad", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Marca un producto como agotado o disponible", description = "Solo productos propios.")
	@ApiResponse(responseCode = "200", description = "La disponibilidad fue cambiada")
	@ApiResponse(responseCode = "400", description = "Falta indicar la disponibilidad",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El producto no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public ProductoResponse cambiarDisponibilidad(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id, @Valid @RequestBody DisponibilidadRequest cambio) {
		return menuService.cambiarDisponibilidad(usuario.getId(), id, cambio.disponible());
	}

	@DeleteMapping("/productos/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Elimina un producto", description = "Solo productos propios.")
	@ApiResponse(responseCode = "204", description = "El producto fue eliminado")
	@ApiResponse(responseCode = "404", description = "El producto no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void eliminarProducto(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		menuService.eliminarProducto(usuario.getId(), id);
	}

}
