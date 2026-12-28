package com.juanfedevmaster.app.pideya.pagos.repository;

import com.juanfedevmaster.app.pideya.pagos.domain.Reembolso;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReembolsoRepository extends JpaRepository<Reembolso, Long> {

	Optional<Reembolso> findByPedidoId(Long pedidoId);

}
