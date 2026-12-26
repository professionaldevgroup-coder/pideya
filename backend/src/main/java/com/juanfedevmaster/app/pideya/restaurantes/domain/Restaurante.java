package com.juanfedevmaster.app.pideya.restaurantes.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "restaurantes")
public class Restaurante {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;

	private String nombre;

	private String descripcion;

	@Enumerated(EnumType.STRING)
	private TipoComida tipoComida;

	private String telefono;

	private String direccion;

	private BigDecimal pedidoMinimo;

	private Double latitud;

	private Double longitud;

	@Enumerated(EnumType.STRING)
	private EstadoRestaurante estado = EstadoRestaurante.SUSPENDIDO;

	@ElementCollection
	@CollectionTable(name = "horarios", joinColumns = @JoinColumn(name = "restaurante_id"))
	@MapKeyColumn(name = "dia")
	@MapKeyEnumerated(EnumType.STRING)
	private Map<DiaSemana, Franja> horario = new HashMap<>();

	protected Restaurante() {
	}

	public Restaurante(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public void cambiarDatos(String nombre, String descripcion, TipoComida tipoComida, String telefono,
			String direccion, BigDecimal pedidoMinimo) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.tipoComida = tipoComida;
		this.telefono = telefono;
		this.direccion = direccion;
		this.pedidoMinimo = pedidoMinimo;
	}

	public void ubicar(double latitud, double longitud) {
		this.latitud = latitud;
		this.longitud = longitud;
	}

	public void cambiarEstado(EstadoRestaurante estado) {
		this.estado = estado;
	}

	public void cambiarHorario(Map<DiaSemana, Franja> nuevo) {
		horario.clear();
		horario.putAll(nuevo);
	}

	/** Recibe la fecha y hora de Bogotá. No depende del estado del restaurante. */
	public boolean estaAbierto(LocalDateTime ahora) {
		DiaSemana hoy = DiaSemana.de(ahora.getDayOfWeek());
		Franja deHoy = horario.get(hoy);
		Franja deAyer = horario.get(hoy.anterior());
		return deHoy != null && deHoy.cubreElMismoDia(ahora.toLocalTime())
				|| deAyer != null && deAyer.cubreElDiaSiguiente(ahora.toLocalTime());
	}

	public boolean tieneUbicacion() {
		return latitud != null && longitud != null;
	}

	public Long getId() {
		return id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public TipoComida getTipoComida() {
		return tipoComida;
	}

	public String getTelefono() {
		return telefono;
	}

	public String getDireccion() {
		return direccion;
	}

	public BigDecimal getPedidoMinimo() {
		return pedidoMinimo;
	}

	public Double getLatitud() {
		return latitud;
	}

	public Double getLongitud() {
		return longitud;
	}

	public EstadoRestaurante getEstado() {
		return estado;
	}

	public Map<DiaSemana, Franja> getHorario() {
		return horario.isEmpty() ? Map.of() : new EnumMap<>(horario);
	}

}
