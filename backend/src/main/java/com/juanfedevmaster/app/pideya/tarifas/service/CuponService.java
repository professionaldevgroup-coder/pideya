package com.juanfedevmaster.app.pideya.tarifas.service;

import com.juanfedevmaster.app.pideya.compartido.error.ConflictoException;
import com.juanfedevmaster.app.pideya.compartido.error.DatoInvalidoException;
import com.juanfedevmaster.app.pideya.compartido.error.NoEncontradoException;
import com.juanfedevmaster.app.pideya.tarifas.domain.Cupon;
import com.juanfedevmaster.app.pideya.tarifas.domain.TipoCupon;
import com.juanfedevmaster.app.pideya.tarifas.domain.UsoCupon;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponAplicadoDto;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponRequest;
import com.juanfedevmaster.app.pideya.tarifas.dto.CuponResponse;
import com.juanfedevmaster.app.pideya.tarifas.repository.CuponRepository;
import com.juanfedevmaster.app.pideya.tarifas.repository.UsoCuponRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CuponService {

	private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");

	private static final Locale COLOMBIA = Locale.of("es", "CO");

	private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

	private static final BigDecimal PORCENTAJE_MAXIMO = BigDecimal.valueOf(100);

	private static final BigDecimal VALOR_FIJO_MAXIMO = BigDecimal.valueOf(1_000_000);

	private final CuponRepository cuponRepository;

	private final UsoCuponRepository usoCuponRepository;

	private final Map<TipoCupon, DescuentoCupon> descuentos;

	private final Clock reloj;

	public CuponService(CuponRepository cuponRepository, UsoCuponRepository usoCuponRepository,
			List<DescuentoCupon> descuentos, Clock reloj) {
		this.cuponRepository = cuponRepository;
		this.usoCuponRepository = usoCuponRepository;
		this.descuentos = descuentos.stream().collect(Collectors.toMap(DescuentoCupon::tipo, Function.identity()));
		this.reloj = reloj;
	}

	@Transactional(readOnly = true)
	public List<CuponResponse> listar() {
		return cuponRepository.findAllByOrderByIdDesc().stream().map(this::respuesta).toList();
	}

	public CuponResponse crear(CuponRequest datos) {
		return guardar(new Cupon(), datos);
	}

	public CuponResponse editar(Long id, CuponRequest datos) {
		Cupon cupon = buscar(id);
		if (cupon.getUsos() > 0 && !cupon.getCodigo().equalsIgnoreCase(datos.codigo())) {
			throw new ConflictoException("codigo", "No puedes cambiar el código de un cupón que ya se usó");
		}
		if (cupon.getUsos() > 0 && cupon.getTipo() != datos.tipo()) {
			throw new ConflictoException("tipo", "No puedes cambiar el tipo de un cupón que ya se usó");
		}
		if (datos.limiteUsos().intValueExact() < cupon.getUsos()) {
			throw new ConflictoException("limiteUsos",
					"El límite no puede ser menor que los usos registrados: " + cupon.getUsos());
		}
		return guardar(cupon, datos);
	}

	public CuponResponse cambiarActivo(Long id, boolean activo) {
		Cupon cupon = buscar(id);
		cupon.cambiarActivo(activo);
		return respuesta(cupon);
	}

	/** Devuelve el id del cupón si el cliente lo puede usar con ese subtotal. Si no, indica el motivo. */
	@Transactional(readOnly = true)
	public Long validar(String codigo, Long usuarioId, BigDecimal subtotal) {
		Cupon cupon = cuponRepository.findByCodigoIgnoreCase(codigo)
				.orElseThrow(() -> new ConflictoException("codigo", "Este cupón no existe"));
		motivoRechazo(cupon, usuarioId, subtotal).ifPresent(motivo -> {
			throw new ConflictoException("codigo", motivo);
		});
		return cupon.getId();
	}

	/** Valida de nuevo un cupón ya aplicado y calcula su descuento. El envío está vacío si no se conoce. */
	@Transactional(readOnly = true)
	public CuponAplicadoDto evaluar(Long cuponId, Long usuarioId, BigDecimal subtotal,
			Optional<BigDecimal> costoEnvio) {
		Cupon cupon = buscar(cuponId);
		Optional<String> motivo = motivoRechazo(cupon, usuarioId, subtotal);
		BigDecimal descuento = motivo.isPresent()
				? BigDecimal.ZERO
				: descuentos.get(cupon.getTipo()).calcular(cupon.getValor(), subtotal, costoEnvio).orElse(null);
		return new CuponAplicadoDto(cupon.getId(), cupon.getCodigo(), cupon.getTipo(), descuento, motivo.orElse(null));
	}

	/**
	 * Lo reserva hasta que termine la transacción y lo valida de nuevo: otro cliente que quiera el último uso espera.
	 * El cupón se lee después de bloquearlo, para contar los usos que se registraron durante la espera.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void bloquearParaPagar(Long cuponId, Long usuarioId, BigDecimal subtotal) {
		cuponRepository.bloquear(cuponId);
		motivoRechazo(buscar(cuponId), usuarioId, subtotal).ifPresent(motivo -> {
			throw new ConflictoException("cupon", motivo + ". No se hizo ningún cobro.");
		});
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void registrarUso(Long cuponId, Long usuarioId, Long pedidoId) {
		usoCuponRepository.save(new UsoCupon(cuponId, usuarioId, pedidoId));
	}

	/** El cliente lo puede usar otra vez mientras siga vigente. No hace nada si el pedido no usó un cupón. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void devolverUso(Long pedidoId) {
		usoCuponRepository.deleteByPedidoId(pedidoId);
	}

	private Optional<String> motivoRechazo(Cupon cupon, Long usuarioId, BigDecimal subtotal) {
		// Va antes del estado: a quien ya lo usó no le sirve saber que además se agotó
		boolean yaUsado = usoCuponRepository.existsByCuponIdAndUsuarioId(cupon.getId(), usuarioId);
		return switch (cupon.estado(reloj.instant())) {
			case INACTIVO -> Optional.of("Este cupón no está activo");
			case VENCIDO -> Optional.of("Este cupón está vencido");
			case PROGRAMADO -> Optional.of("Este cupón se puede usar desde el "
					+ enBogota(cupon.getInicio()).format(FECHA_HORA));
			case AGOTADO -> Optional.of(yaUsado ? "Ya usaste este cupón" : "Este cupón está agotado");
			case VIGENTE -> {
				if (yaUsado) {
					yield Optional.of("Ya usaste este cupón");
				}
				yield subtotal.compareTo(cupon.getCompraMinima()) < 0
						? Optional.of("Este cupón pide una compra mínima de " + enPesos(cupon.getCompraMinima())
								+ ", sin envío")
						: Optional.empty();
			}
		};
	}

	private CuponResponse guardar(Cupon cupon, CuponRequest datos) {
		if (!datos.fin().isAfter(datos.inicio())) {
			throw new DatoInvalidoException("fin", "El fin debe ser posterior al inicio");
		}
		cuponRepository.findByCodigoIgnoreCase(datos.codigo())
				.filter(otro -> !otro.getId().equals(cupon.getId()))
				.ifPresent(otro -> {
					throw codigoRepetido();
				});
		cupon.cambiarDatos(datos.codigo(), datos.tipo(), valor(datos), datos.compraMinima(),
				datos.inicio().atZone(BOGOTA).toInstant(), datos.fin().atZone(BOGOTA).toInstant(),
				datos.limiteUsos().intValueExact());
		try {
			return respuesta(cuponRepository.saveAndFlush(cupon));
		} catch (DataIntegrityViolationException e) {
			// Otra petición guardó el mismo código al mismo tiempo
			throw codigoRepetido();
		}
	}

	private BigDecimal valor(CuponRequest datos) {
		return switch (datos.tipo()) {
			case PORCENTAJE -> enteroHasta(PORCENTAJE_MAXIMO, datos.valor(),
					"Escribe un porcentaje entero entre 1 y 100");
			case VALOR_FIJO -> enteroHasta(VALOR_FIJO_MAXIMO, datos.valor(),
					"Escribe un valor entero entre $1 y $1.000.000");
			case ENVIO_GRATIS -> null;
		};
	}

	private BigDecimal enteroHasta(BigDecimal maximo, BigDecimal valor, String mensaje) {
		if (valor == null || valor.compareTo(BigDecimal.ONE) < 0 || valor.compareTo(maximo) > 0
				|| valor.stripTrailingZeros().scale() > 0) {
			throw new DatoInvalidoException("valor", mensaje);
		}
		return valor;
	}

	private Cupon buscar(Long id) {
		return cuponRepository.findById(id).orElseThrow(() -> new NoEncontradoException("El cupón no existe"));
	}

	private CuponResponse respuesta(Cupon cupon) {
		return new CuponResponse(cupon.getId(), cupon.getCodigo(), cupon.getTipo(), cupon.getValor(),
				cupon.getCompraMinima(), enBogota(cupon.getInicio()), enBogota(cupon.getFin()), cupon.getLimiteUsos(),
				cupon.getUsos(), cupon.isActivo(), cupon.estado(reloj.instant()));
	}

	private LocalDateTime enBogota(Instant instante) {
		return LocalDateTime.ofInstant(instante, BOGOTA);
	}

	private String enPesos(BigDecimal valor) {
		return String.format(COLOMBIA, "$%,d", valor.longValueExact());
	}

	private ConflictoException codigoRepetido() {
		return new ConflictoException("codigo", "Ya existe un cupón con este código");
	}

}
