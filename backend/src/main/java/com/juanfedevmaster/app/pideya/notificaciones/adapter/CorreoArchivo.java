package com.juanfedevmaster.app.pideya.notificaciones.adapter;

import com.juanfedevmaster.app.pideya.notificaciones.service.CorreoService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Correo simulado: cada mensaje queda en un archivo de texto. */
@Component
class CorreoArchivo implements CorreoService {

	private final Path carpeta;

	private final Clock reloj;

	CorreoArchivo(@Value("${pideya.correo.carpeta}") String carpeta, Clock reloj) {
		// Como texto: la conversión de Spring a Path no admite rutas que suben con ".."
		this.carpeta = Path.of(carpeta);
		this.reloj = reloj;
	}

	@Override
	public void enviar(String destinatario, String asunto, String mensaje) {
		String contenido = "Para: %s%nAsunto: %s%n%n%s%n".formatted(destinatario, asunto, mensaje);
		try {
			Files.createDirectories(carpeta);
			Files.writeString(carpeta.resolve(reloj.millis() + "-" + UUID.randomUUID() + ".txt"), contenido);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo guardar el correo", e);
		}
	}

}
