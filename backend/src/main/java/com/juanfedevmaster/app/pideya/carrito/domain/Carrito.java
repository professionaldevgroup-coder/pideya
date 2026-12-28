package com.juanfedevmaster.app.pideya.carrito.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Un carrito por cliente, con productos de un solo restaurante. */
@Entity
@Table(name = "carritos")
public class Carrito {

	public static final int CANTIDAD_MAXIMA = 50;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;

	private Long restauranteId;

	private Long cuponId;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "carrito_id", nullable = false, updatable = false)
	@OrderBy("id")
	private List<LineaCarrito> lineas = new ArrayList<>();

	protected Carrito() {
	}

	public Carrito(Long usuarioId, Long restauranteId) {
		this.usuarioId = usuarioId;
		this.restauranteId = restauranteId;
	}

	public boolean esDeOtroRestaurante(Long restauranteId) {
		return !lineas.isEmpty() && !this.restauranteId.equals(restauranteId);
	}

	/** También quita el cupón. */
	public void vaciarPara(Long restauranteId) {
		lineas.clear();
		cuponId = null;
		this.restauranteId = restauranteId;
	}

	/**
	 * Toma el restaurante y las líneas del otro, sin cupón. Las líneas con el mismo producto y nota se actualizan:
	 * borrarlas y crearlas de nuevo chocaría con la restricción única de la base.
	 */
	public void reemplazarPor(Carrito otro) {
		restauranteId = otro.restauranteId;
		cuponId = null;
		lineas.removeIf(linea -> otro.lineas.stream()
				.noneMatch(nueva -> linea.es(nueva.getProductoId(), nueva.getNota())));
		for (LineaCarrito nueva : otro.lineas) {
			lineas.stream()
					.filter(linea -> linea.es(nueva.getProductoId(), nueva.getNota()))
					.findFirst()
					.ifPresentOrElse(linea -> {
						linea.cambiar(nueva.getCantidad(), nueva.getNota());
						linea.aceptarPrecio(nueva.getPrecioReferencia());
					}, () -> lineas.add(nueva));
		}
	}

	/** Suma a la línea con el mismo producto y nota. Devuelve false, sin cambiar nada, si pasa del máximo. */
	public boolean agregar(Long productoId, String nombre, BigDecimal precio, int cantidad, String nota) {
		Optional<LineaCarrito> igual = lineas.stream().filter(linea -> linea.es(productoId, nota)).findFirst();
		int total = cantidad + igual.map(LineaCarrito::getCantidad).orElse(0);
		if (total > CANTIDAD_MAXIMA) {
			return false;
		}
		igual.ifPresentOrElse(linea -> linea.cambiar(total, nota),
				() -> lineas.add(new LineaCarrito(productoId, nombre, precio, cantidad, nota)));
		return true;
	}

	/** Si queda igual a otra línea, las une en esa. Devuelve false, sin cambiar nada, si pasa del máximo. */
	public boolean cambiar(LineaCarrito linea, int cantidad, String nota) {
		Optional<LineaCarrito> igual = lineas.stream()
				.filter(otra -> otra != linea && otra.es(linea.getProductoId(), nota))
				.findFirst();
		int total = cantidad + igual.map(LineaCarrito::getCantidad).orElse(0);
		if (total > CANTIDAD_MAXIMA) {
			return false;
		}
		igual.ifPresentOrElse(otra -> {
			otra.cambiar(total, nota);
			lineas.remove(linea);
		}, () -> linea.cambiar(cantidad, nota));
		return true;
	}

	public Optional<LineaCarrito> linea(Long lineaId) {
		return lineas.stream().filter(linea -> linea.getId().equals(lineaId)).findFirst();
	}

	public void quitar(LineaCarrito linea) {
		lineas.remove(linea);
	}

	public void aplicarCupon(Long cuponId) {
		this.cuponId = cuponId;
	}

	public void quitarCupon() {
		cuponId = null;
	}

	public Long getCuponId() {
		return cuponId;
	}

	public Long getRestauranteId() {
		return restauranteId;
	}

	public List<LineaCarrito> getLineas() {
		return List.copyOf(lineas);
	}

}
