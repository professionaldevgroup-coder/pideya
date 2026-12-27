package com.juanfedevmaster.app.pideya.restaurantes.service;

import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.restaurantes.domain.Categoria;
import com.juanfedevmaster.app.pideya.restaurantes.domain.Producto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CategoriaRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.CategoriaResponse;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoCarritoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoRequest;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoResponse;
import com.juanfedevmaster.app.pideya.restaurantes.repository.CategoriaRepository;
import com.juanfedevmaster.app.pideya.restaurantes.repository.ProductoRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Todas las operaciones se limitan al restaurante de la cuenta: lo ajeno responde como inexistente. */
@Service
@Transactional
public class MenuService {

	private final CategoriaRepository categoriaRepository;

	private final ProductoRepository productoRepository;

	private final RestauranteService restauranteService;

	public MenuService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
			RestauranteService restauranteService) {
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
		this.restauranteService = restauranteService;
	}

	@Transactional(readOnly = true)
	public List<CategoriaResponse> consultar(Long usuarioId) {
		return categorias(restauranteId(usuarioId));
	}

	/** Lo que ve el cliente: sin categorías vacías. Quien llama comprueba que el restaurante esté activo. */
	@Transactional(readOnly = true)
	public List<CategoriaResponse> consultarPublico(Long restauranteId) {
		return categorias(restauranteId).stream()
				.filter(categoria -> !categoria.productos().isEmpty())
				.toList();
	}

	/** Por identificador. Los eliminados no aparecen. */
	@Transactional(readOnly = true)
	public Map<Long, ProductoCarritoDto> consultarProductos(Collection<Long> ids) {
		return productoRepository.findAllById(ids).stream()
				.map(producto -> new ProductoCarritoDto(producto.getId(), producto.getRestauranteId(),
						producto.getNombre(), producto.getPrecio(), producto.isDisponible()))
				.collect(Collectors.toMap(ProductoCarritoDto::id, Function.identity()));
	}

	private List<CategoriaResponse> categorias(Long restauranteId) {
		Map<Long, List<ProductoResponse>> productos = productoRepository
				.findByRestauranteIdOrderByNombre(restauranteId).stream()
				.map(this::respuesta)
				.collect(Collectors.groupingBy(ProductoResponse::categoriaId));
		return categoriaRepository.findByRestauranteIdOrderByNombre(restauranteId).stream()
				.map(categoria -> new CategoriaResponse(categoria.getId(), categoria.getNombre(),
						productos.getOrDefault(categoria.getId(), List.of())))
				.toList();
	}

	public CategoriaResponse crearCategoria(Long usuarioId, CategoriaRequest datos) {
		Long restauranteId = restauranteId(usuarioId);
		String nombre = datos.nombre().strip();
		if (categoriaRepository.existsByRestauranteIdAndNombreIgnoreCase(restauranteId, nombre)) {
			throw categoriaRepetida();
		}
		Categoria categoria = guardar(new Categoria(restauranteId, nombre));
		return new CategoriaResponse(categoria.getId(), categoria.getNombre(), List.of());
	}

	public void renombrarCategoria(Long usuarioId, Long id, CategoriaRequest datos) {
		Long restauranteId = restauranteId(usuarioId);
		Categoria categoria = buscarCategoria(id, restauranteId);
		String nombre = datos.nombre().strip();
		if (categoriaRepository.existsByRestauranteIdAndNombreIgnoreCaseAndIdNot(restauranteId, nombre, id)) {
			throw categoriaRepetida();
		}
		categoria.cambiarNombre(nombre);
		guardar(categoria);
	}

	public void eliminarCategoria(Long usuarioId, Long id) {
		Categoria categoria = buscarCategoria(id, restauranteId(usuarioId));
		if (productoRepository.existsByCategoriaId(id)) {
			throw categoriaConProductos();
		}
		try {
			categoriaRepository.delete(categoria);
			categoriaRepository.flush();
		} catch (DataIntegrityViolationException e) {
			// Se creó un producto en la categoría entre la consulta y el borrado
			throw categoriaConProductos();
		}
	}

	public ProductoResponse crearProducto(Long usuarioId, ProductoRequest datos) {
		Long restauranteId = restauranteId(usuarioId);
		buscarCategoria(datos.categoriaId(), restauranteId);
		if (productoRepository.existsByRestauranteIdAndNombreIgnoreCase(restauranteId, datos.nombre().strip())) {
			throw productoRepetido();
		}
		Producto producto = new Producto(restauranteId);
		aplicar(producto, datos);
		return respuesta(guardar(producto));
	}

	public ProductoResponse editarProducto(Long usuarioId, Long id, ProductoRequest datos) {
		Long restauranteId = restauranteId(usuarioId);
		Producto producto = buscarProducto(id, restauranteId);
		buscarCategoria(datos.categoriaId(), restauranteId);
		if (productoRepository.existsByRestauranteIdAndNombreIgnoreCaseAndIdNot(restauranteId,
				datos.nombre().strip(), id)) {
			throw productoRepetido();
		}
		aplicar(producto, datos);
		return respuesta(guardar(producto));
	}

	public ProductoResponse cambiarDisponibilidad(Long usuarioId, Long id, boolean disponible) {
		Producto producto = buscarProducto(id, restauranteId(usuarioId));
		producto.cambiarDisponibilidad(disponible);
		return respuesta(producto);
	}

	public void eliminarProducto(Long usuarioId, Long id) {
		productoRepository.delete(buscarProducto(id, restauranteId(usuarioId)));
	}

	private Long restauranteId(Long usuarioId) {
		return restauranteService.buscarPropio(usuarioId).getId();
	}

	private Categoria buscarCategoria(Long id, Long restauranteId) {
		return categoriaRepository.findByIdAndRestauranteId(id, restauranteId)
				.orElseThrow(() -> new NoEncontradoException("La categoría no existe"));
	}

	private Producto buscarProducto(Long id, Long restauranteId) {
		return productoRepository.findByIdAndRestauranteId(id, restauranteId)
				.orElseThrow(() -> new NoEncontradoException("El producto no existe"));
	}

	private void aplicar(Producto producto, ProductoRequest datos) {
		String descripcion = datos.descripcion() == null || datos.descripcion().isBlank()
				? null
				: datos.descripcion().strip();
		producto.cambiarDatos(datos.categoriaId(), datos.nombre().strip(), descripcion, datos.precio());
	}

	private Categoria guardar(Categoria categoria) {
		try {
			return categoriaRepository.saveAndFlush(categoria);
		} catch (DataIntegrityViolationException e) {
			throw categoriaRepetida();
		}
	}

	private Producto guardar(Producto producto) {
		try {
			return productoRepository.saveAndFlush(producto);
		} catch (DataIntegrityViolationException e) {
			throw productoRepetido();
		}
	}

	private ProductoResponse respuesta(Producto producto) {
		return new ProductoResponse(producto.getId(), producto.getCategoriaId(), producto.getNombre(),
				producto.getDescripcion(), producto.getPrecio(), producto.isDisponible());
	}

	private ConflictoException categoriaRepetida() {
		return new ConflictoException("nombre", "Ya tienes una categoría con este nombre");
	}

	private ConflictoException categoriaConProductos() {
		return new ConflictoException("categoria", "Primero mueve o elimina los productos de esta categoría");
	}

	private ConflictoException productoRepetido() {
		return new ConflictoException("nombre", "Ya tienes un producto con este nombre");
	}

}
