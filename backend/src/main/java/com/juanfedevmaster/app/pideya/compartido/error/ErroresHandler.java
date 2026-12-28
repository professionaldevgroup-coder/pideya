package com.juanfedevmaster.app.pideya.compartido.error;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ErroresHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> errores = new LinkedHashMap<>();
		ex.getFieldErrors().forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));

		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Revisa los datos marcados");
		problema.setProperty("errores", errores);
		return handleExceptionInternal(ex, problema, headers, status, request);
	}

	@ExceptionHandler
	ProblemDetail conflicto(ConflictoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setProperty("errores", Map.of(ex.getCampo(), ex.getMessage()));
		return problema;
	}

	@ExceptionHandler
	ProblemDetail estadoCambiado(EstadoCambiadoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setProperty("estadoActual", ex.getEstadoActual());
		return problema;
	}

	@ExceptionHandler
	ProblemDetail noEncontrado(NoEncontradoException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler
	ProblemDetail datoInvalido(DatoInvalidoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problema.setProperty("errores", Map.of(ex.getCampo(), ex.getMessage()));
		return problema;
	}

	@ExceptionHandler
	ProblemDetail pagoRechazado(PagoRechazadoException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED, ex.getMessage());
	}

	@ExceptionHandler
	ProblemDetail servicioNoDisponible(ServicioNoDisponibleException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
	}

	@ExceptionHandler
	ProblemDetail credencialesIncorrectas(BadCredentialsException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
	}

	@ExceptionHandler
	ProblemDetail cuentaBloqueada(CuentaBloqueadaException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
	}

	@ExceptionHandler
	ProblemDetail accesoNoDisponible(AuthenticationServiceException ex) {
		logger.error("No se pudo validar el inicio de sesión", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
				"El sistema no está disponible. Intenta más tarde.");
	}

	@ExceptionHandler
	ProblemDetail sinSesion(AuthenticationException ex, HttpServletRequest request) {
		boolean sesionExpirada = request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid();
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
				sesionExpirada ? "Tu sesión expiró. Inicia sesión de nuevo." : "Inicia sesión para continuar");
		problema.setProperty("sesionExpirada", sesionExpirada);
		return problema;
	}

	@ExceptionHandler
	ProblemDetail sinPermiso(AccessDeniedException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "No tienes permiso para hacer esto");
	}

}
