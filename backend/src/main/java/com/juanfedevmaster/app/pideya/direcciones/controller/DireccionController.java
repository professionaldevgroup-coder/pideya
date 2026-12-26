package com.juanfedevmaster.app.pideya.direcciones.controller;

import com.juanfedevmaster.app.pideya.acceso.service.UsuarioAutenticado;
import com.juanfedevmaster.app.pideya.direcciones.dto.CoberturaResponse;
import com.juanfedevmaster.app.pideya.direcciones.dto.DireccionRequest;
import com.juanfedevmaster.app.pideya.direcciones.dto.DireccionResponse;
import com.juanfedevmaster.app.pideya.direcciones.dto.UbicacionRequest;
import com.juanfedevmaster.app.pideya.direcciones.dto.UbicacionResponse;
import com.juanfedevmaster.app.pideya.direcciones.service.CoberturaService;
import com.juanfedevmaster.app.pideya.direcciones.service.DireccionService;
import com.juanfedevmaster.app.pideya.direcciones.service.MapasService;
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
@RequestMapping("/api/cliente")
@Tag(name = "Mis direcciones", description = "Direcciones y cobertura del cliente con sesión iniciada")
@ApiResponse(responseCode = "401", description = "No hay sesión",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "El rol no tiene permiso, o falta el token CSRF",
		content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
				schema = @Schema(implementation = ProblemDetail.class)))
public class DireccionController {

	private final DireccionService direccionService;

	private final CoberturaService coberturaService;

	private final MapasService mapasService;

	public DireccionController(DireccionService direccionService, CoberturaService coberturaService,
			MapasService mapasService) {
		this.direccionService = direccionService;
		this.coberturaService = coberturaService;
		this.mapasService = mapasService;
	}

	@PostMapping(path = "/ubicaciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Ubica una dirección en el mapa",
			description = "Hasta 5 lugares de Colombia, primero los más probables. No guarda nada. "
					+ "Es POST para que la dirección no quede en la URL.")
	@ApiResponse(responseCode = "200", description = "Lugares encontrados. Vacío si no hay ninguno")
	@ApiResponse(responseCode = "400", description = "El texto no es válido",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "503", description = "El servicio de mapas no está disponible",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<UbicacionResponse> ubicar(@Valid @RequestBody UbicacionRequest ubicacion) {
		return mapasService.buscar(ubicacion.texto());
	}

	@GetMapping(path = "/direcciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Lista mis direcciones", description = "La principal va de primera.")
	@ApiResponse(responseCode = "200", description = "Direcciones guardadas")
	public List<DireccionResponse> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return direccionService.listar(usuario.getId());
	}

	@PostMapping(path = "/direcciones", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Guarda una dirección", description = "La primera queda como principal.")
	@ApiResponse(responseCode = "201", description = "La dirección fue guardada")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos o falta el punto",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe una dirección con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DireccionResponse crear(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@Valid @RequestBody DireccionRequest direccion) {
		return direccionService.crear(usuario.getId(), direccion);
	}

	@PutMapping(path = "/direcciones/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Edita una dirección", description = "No cambia si es la principal.")
	@ApiResponse(responseCode = "200", description = "La dirección fue guardada")
	@ApiResponse(responseCode = "400", description = "Hay datos inválidos o falta el punto",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "La dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Ya existe una dirección con ese nombre",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public DireccionResponse editar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id,
			@Valid @RequestBody DireccionRequest direccion) {
		return direccionService.editar(usuario.getId(), id, direccion);
	}

	@PutMapping("/direcciones/{id}/principal")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Marca una dirección como principal", description = "La anterior deja de serlo.")
	@ApiResponse(responseCode = "204", description = "La dirección es la principal")
	@ApiResponse(responseCode = "404", description = "La dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "Las direcciones cambiaron al mismo tiempo",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void marcarPrincipal(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		direccionService.marcarPrincipal(usuario.getId(), id);
	}

	@DeleteMapping("/direcciones/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Elimina una dirección",
			description = "Si era la principal, pasa a serlo la más antigua de las que quedan.")
	@ApiResponse(responseCode = "204", description = "La dirección fue eliminada")
	@ApiResponse(responseCode = "404", description = "La dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public void eliminar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
		direccionService.eliminar(usuario.getId(), id);
	}

	@GetMapping(path = "/direcciones/{id}/coberturas", produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Valida la cobertura de una dirección",
			description = "Qué restaurantes activos llegan y cuánto cuesta el envío, según la distancia de la ruta. "
					+ "Si el servicio de mapas falla, los restaurantes sin distancia guardada quedan en SIN_VERIFICAR.")
	@ApiResponse(responseCode = "200", description = "Resultado por restaurante")
	@ApiResponse(responseCode = "404", description = "La dirección no existe",
			content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
					schema = @Schema(implementation = ProblemDetail.class)))
	public List<CoberturaResponse> consultarCobertura(@AuthenticationPrincipal UsuarioAutenticado usuario,
			@PathVariable Long id) {
		return coberturaService.consultarActivos(usuario.getId(), id);
	}

}
