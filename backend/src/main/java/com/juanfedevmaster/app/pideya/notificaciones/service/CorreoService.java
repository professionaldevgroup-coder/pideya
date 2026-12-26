package com.juanfedevmaster.app.pideya.notificaciones.service;

public interface CorreoService {

	void enviar(String destinatario, String asunto, String mensaje);

}
