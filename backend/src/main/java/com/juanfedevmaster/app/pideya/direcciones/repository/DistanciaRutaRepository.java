package com.juanfedevmaster.app.pideya.direcciones.repository;

import com.juanfedevmaster.app.pideya.direcciones.domain.DistanciaRuta;
import com.juanfedevmaster.app.pideya.direcciones.domain.DistanciaRutaId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistanciaRutaRepository extends JpaRepository<DistanciaRuta, DistanciaRutaId> {

	List<DistanciaRuta> findByIdDireccionId(Long direccionId);

}
