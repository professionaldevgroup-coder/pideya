package com.juanfedevmaster.app.pideya.restaurantes.dto;

import com.juanfedevmaster.app.pideya.restaurantes.domain.TipoComida;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record DatosRestauranteRequest(
		@Schema(example = "La Hamburguesería")
		@NotBlank(message = "Escribe el nombre")
		@Size(max = 100, message = "El nombre debe tener máximo 100 caracteres")
		String nombre,

		@NotBlank(message = "Escribe la descripción")
		@Size(max = 500, message = "La descripción debe tener máximo 500 caracteres")
		String descripcion,

		@NotNull(message = "Elige el tipo de comida")
		TipoComida tipoComida,

		@Schema(example = "3001234567")
		@NotNull(message = TELEFONO_INVALIDO)
		@Pattern(regexp = "[0-9]{7,10}", message = TELEFONO_INVALIDO)
		String telefono,

		@NotBlank(message = "Escribe la dirección")
		@Size(max = 200, message = "La dirección debe tener máximo 200 caracteres")
		String direccion,

		@Schema(description = "Pesos colombianos, sin decimales", example = "15000")
		@NotNull(message = MINIMO_INVALIDO)
		@DecimalMin(value = "0", message = MINIMO_INVALIDO)
		@DecimalMax(value = "10000000", message = MINIMO_INVALIDO)
		@Digits(integer = 8, fraction = 0, message = MINIMO_INVALIDO)
		BigDecimal pedidoMinimo,

		@Schema(description = "Opcional. Si no se envía, se conserva el punto que ya tenga")
		@Valid
		PuntoDto punto) {

	private static final String TELEFONO_INVALIDO = "Escribe un teléfono de 7 a 10 dígitos";

	private static final String MINIMO_INVALIDO = "Escribe un valor entero entre $0 y $10.000.000";

}
