package com.juanfedevmaster.app.pideya.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PagoRequest(
		@Schema(description = "El total que el cliente vio antes de pagar", example = "25500")
		@NotNull(message = "Falta el total del pedido")
		BigDecimal total,

		@Schema(description = "Admite espacios", example = "4242 4242 4242 4242")
		@NotNull(message = NUMERO_INVALIDO)
		@Pattern(regexp = "[0-9]{16}", message = NUMERO_INVALIDO)
		String numero,

		@Schema(example = "Cliente de ejemplo")
		@NotNull(message = TITULAR_INVALIDO)
		@Size(min = 1, max = 100, message = TITULAR_INVALIDO)
		String titular,

		@Schema(description = "Mes y año. Vale hasta el final del mes", example = "12/30")
		@NotNull(message = VENCIMIENTO_INVALIDO)
		@Pattern(regexp = "(0[1-9]|1[0-2])/[0-9]{2}", message = VENCIMIENTO_INVALIDO)
		String vencimiento,

		@Schema(example = "123")
		@NotNull(message = CODIGO_INVALIDO)
		@Pattern(regexp = "[0-9]{3}", message = CODIGO_INVALIDO)
		String codigo) {

	private static final String NUMERO_INVALIDO = "Escribe los 16 dígitos de la tarjeta";

	private static final String TITULAR_INVALIDO = "Escribe el nombre del titular, de máximo 100 caracteres";

	private static final String VENCIMIENTO_INVALIDO = "Escribe el mes y el año, por ejemplo 08/30";

	private static final String CODIGO_INVALIDO = "Escribe los 3 dígitos del código de seguridad";

	public PagoRequest {
		numero = numero == null ? null : numero.replace(" ", "");
		titular = titular == null ? null : titular.strip();
		vencimiento = vencimiento == null ? null : vencimiento.strip();
		codigo = codigo == null ? null : codigo.strip();
	}

	/** Sin datos de la tarjeta, para que nunca lleguen a un log. */
	@Override
	public String toString() {
		return "PagoRequest[total=" + total + "]";
	}

}
