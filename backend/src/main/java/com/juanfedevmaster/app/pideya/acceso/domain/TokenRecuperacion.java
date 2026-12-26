package com.juanfedevmaster.app.pideya.acceso.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tokens_recuperacion")
public class TokenRecuperacion {

	@Id
	private Long usuarioId;

	private String tokenHash;

	private Instant venceEn;

	protected TokenRecuperacion() {
	}

	public TokenRecuperacion(Long usuarioId, String tokenHash, Instant venceEn) {
		this.usuarioId = usuarioId;
		this.tokenHash = tokenHash;
		this.venceEn = venceEn;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

}
