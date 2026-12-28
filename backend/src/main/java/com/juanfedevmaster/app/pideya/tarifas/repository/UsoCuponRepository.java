package com.juanfedevmaster.app.pideya.tarifas.repository;

import com.juanfedevmaster.app.pideya.tarifas.domain.UsoCupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsoCuponRepository extends JpaRepository<UsoCupon, Long> {

	boolean existsByCuponIdAndUsuarioId(Long cuponId, Long usuarioId);

	void deleteByPedidoId(Long pedidoId);

}
