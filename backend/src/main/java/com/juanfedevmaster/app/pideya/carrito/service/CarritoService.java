package com.juanfedevmaster.app.pideya.carrito.service;

import com.juanfedevmaster.app.pideya.carrito.domain.Carrito;
import com.juanfedevmaster.app.pideya.carrito.domain.EstadoLinea;
import com.juanfedevmaster.app.pideya.carrito.domain.LineaCarrito;
import com.juanfedevmaster.app.pideya.carrito.dto.AceptacionPrecioRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.AgregarProductoRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.CambioPrecioResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.CarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.LineaCarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.LineaRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.ProductoRepetidoDto;
import com.juanfedevmaster.app.pideya.carrito.dto.RepeticionResponse;
import com.juanfedevmaster.app.pideya.carrito.repository.CarritoRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.domain.EstadoCobertura;
import com.juanfedevmaster.app.pideya.direcciones.dto.CoberturaResponse;
import com.juanfedevmaster.app.pideya.direcciones.service.CoberturaService;
import com.juanfedevmaster.app.pideya.direcciones.service.DireccionService;
import com.juanfedevmaster.app.pideya.restaurantes.dto.ProductoCarritoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteActivoDto;
import com.juanfedevmaster.app.pideya.restaurantes.dto.RestauranteCarritoDto;
import com.juanfedevmaster.app.pideya.restaurantes.service.MenuService;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

/**
 * Cada cliente solo ve y cambia su carrito. Sin transacción propia, para no retener una conexión a la base
 * mientras responde el servicio de mapas: el carrito se guarda completo de una vez.
 */
@Service
public class CarritoService {

	private final CarritoRepository carritoRepository;

	private final MenuService menuService;

	private final RestauranteService restauranteService;

	private final DireccionService direccionService;

	private final CoberturaService coberturaService;

	public CarritoService(CarritoRepository carritoRepository, MenuService menuService,
			RestauranteService restauranteService, DireccionService direccionService,
			CoberturaService coberturaService) {
		this.carritoRepository = carritoRepository;
		this.menuService = menuService;
		this.restauranteService = restauranteService;
		this.direccionService = direccionService;
		this.coberturaService = coberturaService;
	}

	public CarritoResponse consultar(Long usuarioId) {
		return carritoRepository.findByUsuarioId(usuarioId).map(this::respuesta).orElseGet(CarritoResponse::vacio);
	}

	public CarritoResponse agregar(Long usuarioId, AgregarProductoRequest datos) {
		ProductoCarritoDto producto = menuService.consultarProductos(List.of(datos.productoId()))
				.get(datos.productoId());
		if (producto == null) {
			throw new NoEncontradoException("El producto no existe");
		}
		RestauranteCarritoDto restaurante = restauranteService.consultarParaCarrito(producto.restauranteId());
		if (!restaurante.activo()) {
			throw new ConflictoException("producto", "Este restaurante no está recibiendo pedidos");
		}
		if (!producto.disponible()) {
			throw new ConflictoException("producto", producto.nombre() + " está agotado");
		}
		validarCobertura(usuarioId, datos.direccionId(), restaurante);

		Carrito carrito = carritoRepository.findByUsuarioId(usuarioId)
				.orElseGet(() -> new Carrito(usuarioId, restaurante.id()));
		if (carrito.esDeOtroRestaurante(restaurante.id()) && !datos.vaciar()) {
			String actual = restauranteService.consultarParaCarrito(carrito.getRestauranteId()).nombre();
			throw new ConflictoException("restaurante",
					"Tu carrito tiene productos de " + actual + ". Si continúas, se vaciará.");
		}
		if (!restaurante.id().equals(carrito.getRestauranteId())) {
			carrito.vaciarPara(restaurante.id());
		}
		if (!carrito.agregar(producto.id(), producto.nombre(), producto.precio(), datos.cantidad().intValueExact(),
				datos.nota())) {
			throw cantidadExcedida();
		}
		return respuesta(guardar(carrito));
	}

	public CarritoResponse cambiarLinea(Long usuarioId, Long lineaId, LineaRequest datos) {
		Carrito carrito = buscar(usuarioId);
		LineaCarrito linea = buscarLinea(carrito, lineaId);
		exigirDisponible(carrito, linea);
		if (!carrito.cambiar(linea, datos.cantidad().intValueExact(), datos.nota())) {
			throw cantidadExcedida();
		}
		return respuesta(guardar(carrito));
	}

	/** Solo acepta el precio que el cliente vio: si volvió a cambiar, tiene que revisarlo. */
	public CarritoResponse aceptarPrecio(Long usuarioId, Long lineaId, AceptacionPrecioRequest datos) {
		Carrito carrito = buscar(usuarioId);
		LineaCarrito linea = buscarLinea(carrito, lineaId);
		BigDecimal actual = exigirDisponible(carrito, linea).precio();
		if (actual.compareTo(datos.precio()) != 0) {
			throw new ConflictoException("precio", "El precio volvió a cambiar. Revisa el nuevo precio.");
		}
		linea.aceptarPrecio(actual);
		return respuesta(guardar(carrito));
	}

	public CarritoResponse quitarLinea(Long usuarioId, Long lineaId) {
		Carrito carrito = buscar(usuarioId);
		carrito.quitar(buscarLinea(carrito, lineaId));
		if (carrito.getLineas().isEmpty()) {
			carritoRepository.delete(carrito);
			return CarritoResponse.vacio();
		}
		return respuesta(guardar(carrito));
	}

	/**
	 * Deja el carrito solo con los productos disponibles, a precio actual y sin cupón. Se guarda de una sola vez:
	 * si algo impide hacerlo, el carrito no cambia.
	 */
	public RepeticionResponse reemplazar(Long usuarioId, Long restauranteId, Long direccionId,
			List<ProductoRepetidoDto> anteriores, boolean confirmado) {
		RestauranteCarritoDto restaurante = restauranteService.consultarParaCarrito(restauranteId);
		if (!restaurante.activo()) {
			throw new ConflictoException("producto", restaurante.nombre() + " no está recibiendo pedidos");
		}
		Map<Long, ProductoCarritoDto> actuales = menuService.consultarProductos(
				anteriores.stream().map(ProductoRepetidoDto::productoId).filter(Objects::nonNull).toList());
		Carrito nuevo = new Carrito(usuarioId, restauranteId);
		Set<String> noAgregados = new LinkedHashSet<>();
		Set<CambioPrecioResponse> cambiosPrecio = new LinkedHashSet<>();
		for (ProductoRepetidoDto anterior : anteriores) {
			ProductoCarritoDto producto = actuales.get(anterior.productoId());
			if (producto == null || !producto.disponible()) {
				noAgregados.add(producto == null ? anterior.nombre() : producto.nombre());
				continue;
			}
			if (!nuevo.agregar(producto.id(), producto.nombre(), producto.precio(), anterior.cantidad(),
					anterior.nota())) {
				throw cantidadExcedida();
			}
			if (producto.precio().compareTo(anterior.precioPagado()) != 0) {
				cambiosPrecio.add(new CambioPrecioResponse(producto.nombre(), anterior.precioPagado(),
						producto.precio()));
			}
		}
		if (nuevo.getLineas().isEmpty()) {
			throw new ConflictoException("producto",
					"No hay nada para agregar. No están disponibles: " + String.join(", ", noAgregados) + ".");
		}
		validarCobertura(usuarioId, direccionId, restaurante);

		Carrito carrito = carritoRepository.findByUsuarioId(usuarioId).orElse(null);
		if (carrito == null) {
			guardar(nuevo);
		} else {
			if (!carrito.getLineas().isEmpty() && !confirmado) {
				throw new ConflictoException("reemplazar",
						"Tu carrito tiene productos. Si continúas, se reemplazarán por los de este pedido.");
			}
			carrito.reemplazarPor(nuevo);
			guardar(carrito);
		}
		return new RepeticionResponse(List.copyOf(noAgregados), List.copyOf(cambiosPrecio));
	}

	public void vaciar(Long usuarioId) {
		carritoRepository.findByUsuarioId(usuarioId).ifPresent(carritoRepository::delete);
	}

	private void validarCobertura(Long usuarioId, Long direccionId, RestauranteCarritoDto restaurante) {
		EstadoCobertura estado = cobertura(direccionService.buscarPropia(usuarioId, direccionId), restaurante).estado();
		if (estado == EstadoCobertura.SIN_COBERTURA || estado == EstadoCobertura.SIN_RUTA) {
			throw new ConflictoException("cobertura", restaurante.nombre() + " no entrega en esta dirección");
		}
	}

	CoberturaResponse cobertura(Direccion direccion, Long restauranteId) {
		return cobertura(direccion, restauranteService.consultarParaCarrito(restauranteId));
	}

	private CoberturaResponse cobertura(Direccion direccion, RestauranteCarritoDto restaurante) {
		return coberturaService
				.calcular(direccion,
						List.of(new RestauranteActivoDto(restaurante.id(), restaurante.nombre(), restaurante.punto())))
				.getFirst();
	}

	private Carrito buscar(Long usuarioId) {
		return carritoRepository.findByUsuarioId(usuarioId).orElseThrow(this::lineaInexistente);
	}

	private LineaCarrito buscarLinea(Carrito carrito, Long lineaId) {
		return carrito.linea(lineaId).orElseThrow(this::lineaInexistente);
	}

	private ProductoCarritoDto exigirDisponible(Carrito carrito, LineaCarrito linea) {
		ProductoCarritoDto producto = productos(List.of(linea)).get(linea.getProductoId());
		RestauranteCarritoDto restaurante = restauranteService.consultarParaCarrito(carrito.getRestauranteId());
		if (estado(producto, restaurante) != EstadoLinea.DISPONIBLE) {
			throw new ConflictoException("producto",
					linea.getNombreProducto() + " no está disponible. Solo puedes quitarlo del carrito.");
		}
		return producto;
	}

	Carrito guardar(Carrito carrito) {
		try {
			return carritoRepository.save(carrito);
		} catch (DataIntegrityViolationException | OptimisticLockingFailureException e) {
			// Otra petición del mismo cliente guardó antes
			throw new ConflictoException("carrito", "Tu carrito cambió mientras tanto. Intenta de nuevo.");
		}
	}

	private Map<Long, ProductoCarritoDto> productos(List<LineaCarrito> lineas) {
		return menuService.consultarProductos(
				lineas.stream().map(LineaCarrito::getProductoId).filter(Objects::nonNull).toList());
	}

	private EstadoLinea estado(ProductoCarritoDto producto, RestauranteCarritoDto restaurante) {
		if (producto == null) {
			return EstadoLinea.ELIMINADO;
		}
		if (!restaurante.activo()) {
			return EstadoLinea.NO_DISPONIBLE;
		}
		return producto.disponible() ? EstadoLinea.DISPONIBLE : EstadoLinea.AGOTADO;
	}

	CarritoResponse respuesta(Carrito carrito) {
		RestauranteCarritoDto restaurante = restauranteService.consultarParaCarrito(carrito.getRestauranteId());
		Map<Long, ProductoCarritoDto> productos = productos(carrito.getLineas());
		List<LineaCarritoResponse> lineas = carrito.getLineas().stream()
				.map(linea -> respuesta(linea, productos.get(linea.getProductoId()), restaurante))
				.toList();
		BigDecimal subtotal = lineas.stream()
				.filter(linea -> linea.estado() == EstadoLinea.DISPONIBLE)
				.map(LineaCarritoResponse::valor)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal faltante = restaurante.pedidoMinimo().subtract(subtotal).max(BigDecimal.ZERO);
		boolean hayDisponibles = lineas.stream().anyMatch(linea -> linea.estado() == EstadoLinea.DISPONIBLE);
		return new CarritoResponse(restaurante.id(), restaurante.nombre(), restaurante.abierto(), lineas, subtotal,
				restaurante.pedidoMinimo(), faltante, hayDisponibles && faltante.signum() == 0);
	}

	private LineaCarritoResponse respuesta(LineaCarrito linea, ProductoCarritoDto producto,
			RestauranteCarritoDto restaurante) {
		EstadoLinea estado = estado(producto, restaurante);
		BigDecimal precio = producto == null ? linea.getPrecioReferencia() : producto.precio();
		boolean cambio = estado == EstadoLinea.DISPONIBLE && precio.compareTo(linea.getPrecioReferencia()) != 0;
		return new LineaCarritoResponse(linea.getId(), linea.getProductoId(),
				producto == null ? linea.getNombreProducto() : producto.nombre(), linea.getNota(),
				linea.getCantidad(), precio, cambio ? linea.getPrecioReferencia() : null,
				precio.multiply(BigDecimal.valueOf(linea.getCantidad())), estado);
	}

	private ConflictoException cantidadExcedida() {
		return new ConflictoException("cantidad",
				"Puedes pedir máximo " + Carrito.CANTIDAD_MAXIMA + " unidades de un producto con la misma nota");
	}

	private NoEncontradoException lineaInexistente() {
		return new NoEncontradoException("El producto no está en tu carrito");
	}

}
