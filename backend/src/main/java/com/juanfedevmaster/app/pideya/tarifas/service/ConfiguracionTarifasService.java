package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.tarifas.domain.Tarifas;
import com.juanfedevmaster.app.pideya.tarifas.dto.TarifasDto;
import com.juanfedevmaster.app.pideya.tarifas.repository.TarifasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConfiguracionTarifasService {

	private final TarifasRepository tarifasRepository;

	public ConfiguracionTarifasService(TarifasRepository tarifasRepository) {
		this.tarifasRepository = tarifasRepository;
	}

	@Transactional(readOnly = true)
	public TarifasDto consultar() {
		return respuesta(buscar());
	}

	public TarifasDto guardar(TarifasDto datos) {
		if (datos.coberturaMaximaKm().compareTo(datos.distanciaBaseKm()) < 0) {
			throw new DatoInvalidoException("coberturaMaximaKm",
					"La cobertura máxima no puede ser menor que la distancia de la tarifa base");
		}
		Tarifas tarifas = buscar();
		tarifas.cambiar(datos.tarifaBase(), datos.distanciaBaseKm(), datos.tarifaAdicional(),
				datos.coberturaMaximaKm());
		return respuesta(tarifas);
	}

	private Tarifas buscar() {
		return tarifasRepository.findById(Tarifas.ID).orElseThrow();
	}

	private TarifasDto respuesta(Tarifas tarifas) {
		return new TarifasDto(tarifas.getTarifaBase(), tarifas.getDistanciaBaseKm(), tarifas.getTarifaAdicional(),
				tarifas.getCoberturaMaximaKm());
	}

}
