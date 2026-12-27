package com.juanfedevmaster.app.pideya.carrito.service;

import com.juanfedevmaster.app.pideya.carrito.domain.Carrito;
import com.juanfedevmaster.app.pideya.carrito.domain.EstadoLinea;
import com.juanfedevmaster.app.pideya.carrito.dto.AplicarCuponRequest;
import com.juanfedevmaster.app.pideya.carrito.dto.CarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.LineaCarritoResponse;
import com.juanfedevmaster.app.pideya.carrito.dto.ResumenResponse;
import com.juanfedevmaster.app.pideya.carrito.repository.CarritoRepository;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Direccion;
import com.juanfedevmaster.app.pideya.direcciones.dto.CoberturaResponse;
import com.juanfedevmaster.app.pideya.direcciones.service.DireccionService;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponAplicadoDto;
import com.juanfedevmaster.app.pideya.tarifas.service.CuponService;
import com.juanfedevmaster.app.pideya.tarifas.service.TiempoEntregaService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Sin transacción propia, para no retener una conexión a la base mientras responde el servicio de mapas. */
@Service
public class ResumenService {

	private final CarritoRepository carritoRepository;

	private final CarritoService carritoService;

	private final DireccionService direccionService;

	private final CuponService cuponService;

	private final TiempoEntregaService tiempoEntregaService;

	public ResumenService(CarritoRepository carritoRepository, CarritoService carritoService,
			DireccionService direccionService, CuponService cuponService, TiempoEntregaService tiempoEntregaService) {
		this.carritoRepository = carritoRepository;
		this.carritoService = carritoService;
		this.direccionService = direccionService;
		this.cuponService = cuponService;
		this.tiempoEntregaService = tiempoEntregaService;
	}

	public ResumenResponse consultar(Long usuarioId, Long direccionId) {
		Direccion direccion = direccionService.buscarPropia(usuarioId, direccionId);
		return carritoRepository.findByUsuarioId(usuarioId)
				.map(carrito -> resumir(usuarioId, carrito, direccion))
				.orElseGet(ResumenResponse::vacio);
	}

	/** Si se rechaza, se conserva el cupón que ya estaba aplicado. */
	public void aplicarCupon(Long usuarioId, AplicarCuponRequest datos) {
		Carrito carrito = carritoRepository.findByUsuarioId(usuarioId)
				.orElseThrow(() -> new ConflictoException("codigo", "Agrega productos antes de aplicar un cupón"));
		BigDecimal subtotal = carritoService.respuesta(carrito).subtotal();
		carrito.aplicarCupon(cuponService.validar(datos.codigo(), usuarioId, subtotal));
		carritoService.guardar(carrito);
	}

	public void quitarCupon(Long usuarioId) {
		carritoRepository.findByUsuarioId(usuarioId).ifPresent(carrito -> {
			carrito.quitarCupon();
			carritoService.guardar(carrito);
		});
	}

	private ResumenResponse resumir(Long usuarioId, Carrito carrito, Direccion direccion) {
		CarritoResponse detalle = carritoService.respuesta(carrito);
		CoberturaResponse cobertura = carritoService.cobertura(direccion, carrito.getRestauranteId());
		// Solo hay costo de envío si hay cobertura
		Optional<BigDecimal> costoEnvio = Optional.ofNullable(cobertura.costoEnvio());
		CuponAplicadoDto cupon = carrito.getCuponId() == null
				? null
				: cuponService.evaluar(carrito.getCuponId(), usuarioId, detalle.subtotal(), costoEnvio);
		BigDecimal descuento = cupon == null ? BigDecimal.ZERO : cupon.descuento();
		return new ResumenResponse(detalle, cobertura.estado(), cobertura.distanciaKm(), cobertura.costoEnvio(),
				descuento,
				costoEnvio.map(envio -> detalle.subtotal().add(envio).subtract(descuento)).orElse(null),
				costoEnvio.map(envio -> tiempoEntregaService.calcularMinutos(cobertura.distanciaKm())).orElse(null),
				cupon, impedimentos(detalle));
	}

	private List<String> impedimentos(CarritoResponse carrito) {
		List<String> impedimentos = new ArrayList<>();
		if (carrito.lineas().stream().anyMatch(linea -> linea.estado() == EstadoLinea.NO_DISPONIBLE)) {
			impedimentos.add(carrito.restauranteNombre() + " no está recibiendo pedidos");
		}
		if (!carrito.abierto()) {
			impedimentos.add(carrito.restauranteNombre() + " está cerrado en este momento");
		}
		for (LineaCarritoResponse linea : carrito.lineas()) {
			if (linea.estado() != EstadoLinea.DISPONIBLE) {
				impedimentos.add(linea.nombre() + " no está disponible y no suma al pedido. Quítalo del carrito");
			} else if (linea.precioAnterior() != null) {
				impedimentos.add("El precio de " + linea.nombre() + " cambió. Revísalo en el carrito");
			}
		}
		if (!carrito.cumpleMinimo()) {
			impedimentos.add("Tu pedido no llega al mínimo del restaurante");
		}
		return impedimentos;
	}

}
