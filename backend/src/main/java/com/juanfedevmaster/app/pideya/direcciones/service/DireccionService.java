package com.juanfedevmaster.app.pideya.direcciones.service;

import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.direcciones.dto.DireccionRequest;
import com.juanfedevmaster.app.pideya.direcciones.dto.DireccionResponse;
import com.juanfedevmaster.app.pideya.direcciones.repository.DireccionRepository;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Todas las operaciones se limitan al cliente de la sesión: lo ajeno responde como inexistente. */
@Service
@Transactional
public class DireccionService {

	private final DireccionRepository direccionRepository;

	public DireccionService(DireccionRepository direccionRepository) {
		this.direccionRepository = direccionRepository;
	}

	@Transactional(readOnly = true)
	public List<DireccionResponse> listar(Long usuarioId) {
		return direccionRepository.findByUsuarioIdOrderByPrincipalDescIdAsc(usuarioId).stream()
				.map(this::respuesta)
				.toList();
	}

	public DireccionResponse crear(Long usuarioId, DireccionRequest datos) {
		if (direccionRepository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, datos.nombre())) {
			throw nombreRepetido();
		}
		boolean esLaPrimera = !direccionRepository.existsByUsuarioId(usuarioId);
		Direccion direccion = new Direccion(usuarioId, esLaPrimera);
		aplicar(direccion, datos);
		return respuesta(guardar(direccion));
	}

	public DireccionResponse editar(Long usuarioId, Long id, DireccionRequest datos) {
		Direccion direccion = buscarPropia(usuarioId, id);
		if (direccionRepository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(usuarioId, datos.nombre(), id)) {
			throw nombreRepetido();
		}
		aplicar(direccion, datos);
		return respuesta(guardar(direccion));
	}

	public void marcarPrincipal(Long usuarioId, Long id) {
		Direccion nueva = buscarPropia(usuarioId, id);
		direccionRepository.findByUsuarioIdAndPrincipalTrue(usuarioId)
				.ifPresent(anterior -> anterior.cambiarPrincipal(false));
		// La base no admite dos principales: la anterior se guarda antes de marcar la nueva
		direccionRepository.flush();
		nueva.cambiarPrincipal(true);
		guardar(nueva);
	}

	public void eliminar(Long usuarioId, Long id) {
		Direccion direccion = buscarPropia(usuarioId, id);
		direccionRepository.delete(direccion);
		direccionRepository.flush();
		if (direccion.isPrincipal()) {
			direccionRepository.findFirstByUsuarioIdOrderById(usuarioId).ifPresent(masAntigua -> {
				masAntigua.cambiarPrincipal(true);
				guardar(masAntigua);
			});
		}
	}

	@Transactional(readOnly = true)
	public Direccion buscarPropia(Long usuarioId, Long id) {
		return direccionRepository.findByIdAndUsuarioId(id, usuarioId)
				.orElseThrow(() -> new NoEncontradoException("La dirección no existe"));
	}

	private void aplicar(Direccion direccion, DireccionRequest datos) {
		direccion.cambiarDatos(datos.nombre(), datos.direccion(), datos.indicaciones(),
				new Punto(datos.punto().latitud(), datos.punto().longitud()));
	}

	private Direccion guardar(Direccion direccion) {
		try {
			return direccionRepository.saveAndFlush(direccion);
		} catch (DataIntegrityViolationException e) {
			// Otra petición del mismo cliente guardó el mismo nombre u otra principal al mismo tiempo
			throw new ConflictoException("direccion", "Tus direcciones cambiaron mientras guardabas. Intenta de nuevo.");
		}
	}

	private DireccionResponse respuesta(Direccion direccion) {
		Punto punto = direccion.getPunto();
		return new DireccionResponse(direccion.getId(), direccion.getNombre(), direccion.getDireccion(),
				direccion.getIndicaciones(), new PuntoDto(punto.latitud(), punto.longitud()), direccion.isPrincipal());
	}

	private ConflictoException nombreRepetido() {
		return new ConflictoException("nombre", "Ya tienes una dirección con este nombre");
	}

}
