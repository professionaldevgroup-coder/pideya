package com.juanfedevmaster.app.pideya.pagos.repository;

import com.juanfedevmaster.app.pideya.pagos.domain.Pago;
import com.juanfedevmaster.app.pideya.pagos.domain.ResultadoPago;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {

	List<Pago> findByPedidoIdOrderById(Long pedidoId);

	Optional<Pago> findByPedidoIdAndResultado(Long pedidoId, ResultadoPago resultado);

}
