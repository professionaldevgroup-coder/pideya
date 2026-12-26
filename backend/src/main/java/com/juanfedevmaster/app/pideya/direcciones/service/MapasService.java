package com.juanfedevmaster.app.pideya.direcciones.service;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.direcciones.dto.UbicacionResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MapasService {

	/**
	 * Lugares que coinciden con el texto, del más al menos probable.
	 *
	 * @throws ServicioNoDisponibleException si el servicio externo falla
	 */
	List<UbicacionResponse> buscar(String texto);

	/**
	 * Metros de la ruta desde cada origen hasta el destino, en el orden de los orígenes y en una sola petición.
	 * El valor está vacío si no hay ruta.
	 *
	 * @throws ServicioNoDisponibleException si el servicio externo falla
	 */
	List<Optional<BigDecimal>> distanciasDeRuta(List<Punto> origenes, Punto destino);

}
