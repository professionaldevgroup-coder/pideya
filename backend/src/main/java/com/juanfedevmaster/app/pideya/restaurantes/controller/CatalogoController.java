package com.juanfedevmaster.app.pideya.restaurantes.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CatalogoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.MenuCatalogoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cliente/restaurantes")
@Tag(name = "Catálogo", description = "Restaurantes y menús que ve el cliente")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class CatalogoController {

	private final CatalogoService catalogoService;

	public CatalogoController(CatalogoService catalogoService) {
		this.catalogoService = catalogoService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Restaurantes que llegan a una dirección",
			description = "Activos con cobertura, o sin verificar si openrouteservice falla. "
					+ "Primero los abiertos y luego por nombre.")
	@ApiResponse(responseCode = "200", description = "Restaurantes. Vacío si ninguno llega")
	@ApiResponse(responseCode = "400", description = "Falta la dirección",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<CatalogoResponse> listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@RequestParam Long direccionId) {
		return catalogoService.listar(usuario.getId(), direccionId);
	}

	@GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Menú de un restaurante",
			description = "Categorías con productos. Sin dirección no se informa cobertura ni envío.")
	@ApiResponse(responseCode = "200", description = "Restaurante y menú, aunque no llegue a la dirección")
	@ApiResponse(responseCode = "404",
			description = "El restaurante no existe o está suspendido, o la dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public MenuCatalogoResponse consultarMenu(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id, @RequestParam(required = false) Long direccionId) {
		return catalogoService.consultarMenu(usuario.getId(), id, direccionId);
	}

}
