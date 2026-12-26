package com.juanfedevmaster.app.pideya.compartido.salud;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class SaludService {

	private static final Logger log = LoggerFactory.getLogger(SaludService.class);

	private final JdbcTemplate jdbcTemplate;

	public SaludService(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public boolean baseDeDatosConectada() {
		try {
			jdbcTemplate.queryForObject("SELECT 1", Integer.class);
			return true;
		} catch (DataAccessException e) {
			log.warn("No se pudo consultar la base de datos", e);
			return false;
		}
	}

}
