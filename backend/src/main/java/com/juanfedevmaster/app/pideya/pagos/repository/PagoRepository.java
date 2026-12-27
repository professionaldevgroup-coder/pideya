package com.juanfedevmaster.app.pideya.pagos.repository;

import com.juanfedevmaster.app.pideya.pagos.domain.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {

	List<Pago> findByPedidoIdOrderById(Long pedidoId);

}
