package com.juanfedevmaster.app.pideya.acceso.service;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.domain.Usuario;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class UsuarioAutenticado extends User {

	private final Long id;

	private final String nombre;

	private final Rol rol;

	private final int versionContrasena;

	public UsuarioAutenticado(Usuario usuario) {
		super(usuario.getCorreo(), usuario.getContrasenaHash(),
				AuthorityUtils.createAuthorityList("ROLE_" + usuario.getRol().name()));
		this.id = usuario.getId();
		this.nombre = usuario.getNombre();
		this.rol = usuario.getRol();
		this.versionContrasena = usuario.getVersionContrasena();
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
		return getUsername();
	}

	public Rol getRol() {
		return rol;
	}

}
