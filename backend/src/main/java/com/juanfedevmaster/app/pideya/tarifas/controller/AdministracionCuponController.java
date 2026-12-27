package com.juanfedevmaster.app.pideya.tarifas.controller;

import com.juanfedevmaster.app.pideya.tarifas.dto.CuponRequest;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponResponse;
import com.juanfedevmaster.app.pideya.tarifas.dto.EstadoCuponRequest;
import com.juanfedevmaster.app.pideya.tarifas.service.CuponService;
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
@RequestMapping("/api/administracion/cupones")
@Tag(name = "Cupones", description = "Solo para el administrador. No se eliminan: se desactivan")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class AdministracionCuponController {

	private final CuponService cuponService;

	public AdministracionCuponController(CuponService cuponService) {
		this.cuponService = cuponService;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Lista los cupones", description = "Todos, con sus usos y su estado. Primero los más nuevos.")
	@ApiResponse(responseCode = "200", description = "Cupones registrados")
	public List<CuponResponse> listar() {
		return cuponService.listar();
	}

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crea un cupón", description = "Queda activo. Las fechas van en hora de Bogotá.")
	@ApiResponse(responseCode = "201", description = "El cupón fue creado")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "El código ya existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CuponResponse crear(@Valid @RequestBody CuponRequest cupon) {
		return cuponService.crear(cupon);
	}

	@PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Edita un cupón", description = "Aplica desde la siguiente validación. No cambia si está activo.")
	@ApiResponse(responseCode = "200", description = "Los datos fueron guardados")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El cupón no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409",
			description = "El código ya existe, el límite es menor que los usos, o el cupón ya se usó y cambia su código o tipo",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CuponResponse editar(@PathVariable Long id, @Valid @RequestBody CuponRequest cupon) {
		return cuponService.editar(id, cupon);
	}

	@PutMapping(path = "/{id}/estado", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Activa o desactiva un cupón", description = "Inactivo, ningún cliente lo puede usar.")
	@ApiResponse(responseCode = "200", description = "El estado fue cambiado")
	@ApiResponse(responseCode = "400", description = "Falta el estado",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "El cupón no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public CuponResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoCuponRequest estado) {
		return cuponService.cambiarActivo(id, estado.activo());
	}

}
