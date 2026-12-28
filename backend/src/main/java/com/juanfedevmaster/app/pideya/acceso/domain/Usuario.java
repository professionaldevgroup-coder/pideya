package com.juanfedevmaster.app.pideya.acceso.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nombre;

	private String correo;

	private String contrasenaHash;

	@Enumerated(EnumType.STRING)
	private Rol rol;

	private int versionContrasena;

	private boolean bloqueado;

	protected Usuario() {
	}

	public Usuario(String nombre, String correo, String contrasenaHash, Rol rol) {
		this.nombre = nombre;
		this.correo = correo;
		this.contrasenaHash = contrasenaHash;
		this.rol = rol;
	}

	public void cambiarNombre(String nombre) {
		this.nombre = nombre;
	}

	public void cambiarContrasena(String contrasenaHash) {
		this.contrasenaHash = contrasenaHash;
		this.versionContrasena++;
	}

	/** Sube la versión para cerrar las sesiones abiertas, que así siguen cerradas al desbloquear. */
	public void bloquear() {
		if (!bloqueado) {
			bloqueado = true;
			versionContrasena++;
		}
	}

	public void desbloquear() {
		bloqueado = false;
	}

	public boolean isBloqueado() {
		return bloqueado;
	}

	public int getVersionContrasena() {
		return versionContrasena;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getCorreo() {
		return correo;
	}

	public String getContrasenaHash() {
		return contrasenaHash;
	}

	public Rol getRol() {
		return rol;
	}

}
