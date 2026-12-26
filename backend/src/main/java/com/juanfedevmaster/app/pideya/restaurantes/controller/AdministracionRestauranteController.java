package com.juanfedevmaster.app.pideya.restaurantes.controller;

import com.juanfedevmaster.app.pideya.restaurantes.dto.DatosRestauranteRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.EstadoRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RegistroRestauranteRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteResponse;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administracion/restaurantes")
@Tag(name = "Administración de restaurantes", description = "Solo para el administrador")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class AdministracionRestauranteController {

	private final RestauranteService restauranteService;

	public AdministracionRestauranteController(RestauranteService restauranteService) {
		this.restauranteService = restauranteService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Lista los restaurantes", description = "Todos, ordenados por nombre.")
	@ApiResponse(responseCode = "200", description = "Restaurantes registrados")
	public List<RestauranteResponse> listar() {
		return restauranteService.listar();
	}

	@GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Consulta un restaurante", description = "Datos de un restaurante.")
	@ApiResponse(responseCode = "200", description = "Datos del restaurante")
	@ApiResponse(responseCode = "404", description = "El restaurante no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public RestauranteResponse consultar(@PathVariable Long id) {
		return restauranteService.consultar(id);
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Registra un restaurante",
			description = "Crea el restaurante, suspendido, junto con su cuenta de acceso.")
	@ApiResponse(responseCode = "201", description = "El restaurante fue creado")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El nombre o el correo ya están registrados",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public RestauranteResponse registrar(@Valid @RequestBody RegistroRestauranteRequest registro) {
		return restauranteService.registrar(registro);
	}

	@PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Edita un restaurante", description = "No cambia la cuenta ni el estado.")
	@ApiResponse(responseCode = "200", description = "Los datos fueron guardados")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El restaurante no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El nombre ya está registrado",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public RestauranteResponse editar(@PathVariable Long id, @Valid @RequestBody DatosRestauranteRequest datos) {
		return restauranteService.editar(id, datos);
	}

	@PutMapping(path = "/{id}/estado", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Activa o suspende un restaurante",
			description = "Para activar se exige ubicación, horario y un producto disponible.")
	@ApiResponse(responseCode = "200", description = "El estado fue cambiado")
	@ApiResponse(responseCode = "400", description = "El estado no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El restaurante no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Faltan requisitos para activar. El detalle dice cuáles",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public RestauranteResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest estado) {
		return restauranteService.cambiarEstado(id, estado.estado());
	}

}
