package com.juanfedevmaster.app.pideya.pedidos.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;

	@Enumerated(EnumType.STRING)
	private EstadoPedido estado;

	@Embedded
	private ContenidoPedido contenido;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "pedido_id", nullable = false, updatable = false)
	@OrderBy("id")
	private List<LineaPedido> lineas = new ArrayList<>();

	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name = "pedido_id", nullable = false, updatable = false)
	@OrderBy("id")
	private List<CambioEstado> cambiosEstado = new ArrayList<>();

	protected Pedido() {
	}

	public Pedido(Long usuarioId, Instant ahora) {
		this.usuarioId = usuarioId;
		cambiarEstado(EstadoPedido.CREADO, ahora);
	}

	/** Solo mientras no se haya pagado. */
	public void cambiarContenido(ContenidoPedido contenido, List<LineaPedido> lineas) {
		exigirSinPagar();
		this.contenido = contenido;
		this.lineas.clear();
		this.lineas.addAll(lineas);
	}

	public boolean contiene(ContenidoPedido contenido, List<LineaPedido> lineas) {
		if (!this.contenido.equals(contenido) || this.lineas.size() != lineas.size()) {
			return false;
		}
		for (int i = 0; i < lineas.size(); i++) {
			if (!this.lineas.get(i).esIgualA(lineas.get(i))) {
				return false;
			}
		}
		return true;
	}

	public boolean estaSinPagar() {
		return estado == EstadoPedido.CREADO;
	}

	public void pagar(Instant ahora) {
		exigirSinPagar();
		cambiarEstado(EstadoPedido.PAGADO, ahora);
	}

	private void exigirSinPagar() {
		if (!estaSinPagar()) {
			throw new IllegalStateException("El pedido ya no está sin pagar");
		}
	}

	private void cambiarEstado(EstadoPedido nuevo, Instant ahora) {
		estado = nuevo;
		cambiosEstado.add(new CambioEstado(nuevo, ahora));
	}

	public Long getId() {
		return id;
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public ContenidoPedido getContenido() {
		return contenido;
	}

	public List<LineaPedido> getLineas() {
		return List.copyOf(lineas);
	}

	public List<CambioEstado> getCambiosEstado() {
		return List.copyOf(cambiosEstado);
	}

}
