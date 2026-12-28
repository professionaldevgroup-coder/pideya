package com.juanfedevmaster.app.pideya.administracion.service;

import com.juanfedevmaster.app.pideya.acceso.domain.Rol;
import com.juanfedevmaster.app.pideya.acceso.dto.CuentaDto;
import com.juanfedevmaster.app.pideya.acceso.service.UsuarioService;
import com.juanfedevmaster.app.pideya.administracion.dto.UsuariosResponse;
import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.pedidos.service.PedidoService;
import com.juanfedevmaster.app.pideya.restaurantes.service.RestauranteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioAdministracionService {

	private static final int POR_PAGINA = 10;

	private static final int PAGINA_MAXIMA = 1_000_000;

	private final UsuarioService usuarioService;

	private final RestauranteService restauranteService;

	private final PedidoService pedidoService;

	public UsuarioAdministracionService(UsuarioService usuarioService, RestauranteService restauranteService,
			PedidoService pedidoService) {
		this.usuarioService = usuarioService;
		this.restauranteService = restauranteService;
		this.pedidoService = pedidoService;
	}

	@Transactional(readOnly = true)
	public UsuariosResponse listar(String texto, Rol rol, Boolean bloqueado, int pagina) {
		if (pagina < 1) {
			throw new DatoInvalidoException("pagina", "La página no existe");
		}
		// Con un número enorme, la posición en la base se desbordaría
		int indice = Math.min(pagina, PAGINA_MAXIMA) - 1;
		Page<CuentaDto> cuentas = usuarioService.buscarCuentas(texto, rol, bloqueado,
				PageRequest.of(indice, POR_PAGINA));
		return new UsuariosResponse(cuentas.getContent(), pagina, cuentas.getTotalPages());
	}

	/**
	 * La cuenta se retiene antes de contar los pedidos: un pago simultáneo o ya se guardó y se cuenta, o espera y
	 * encuentra la cuenta bloqueada.
	 */
	@Transactional
	public CuentaDto cambiarBloqueo(Long id, boolean bloqueado) {
		CuentaDto cuenta = usuarioService.retenerParaBloquear(id);
		if (bloqueado && !cuenta.bloqueado()) {
			validarBloqueo(cuenta);
		}
		return usuarioService.cambiarBloqueo(id, bloqueado);
	}

	private void validarBloqueo(CuentaDto cuenta) {
		if (cuenta.rol() == Rol.ADMINISTRADOR) {
			throw new ConflictoException("bloqueado", "Las cuentas de administrador no se pueden bloquear");
		}
		if (cuenta.rol() != Rol.RESTAURANTE) {
			return;
		}
		long pendientes = pedidoService.contarPorDespachar(restauranteService.consultarIdPropio(cuenta.id()));
		if (pendientes > 0) {
			throw new ConflictoException("bloqueado", "No se puede bloquear: el restaurante tiene " + pendientes
					+ (pendientes == 1 ? " pedido" : " pedidos")
					+ " sin despachar. Suspéndelo primero para que los termine.");
		}
	}

}
