package com.juanfedevmaster.app.pideya.direcciones.adapter;

import com.juanfedevmaster.app.pideya.compartido.error.ServicioNoDisponibleException;
import com.juanfedevmaster.app.pideya.direcciones.domain.Punto;
import com.juanfedevmaster.app.pideya.direcciones.dto.UbicacionResponse;
import com.juanfedevmaster.app.pideya.direcciones.service.MapasService;
import com.juanfedevmaster.app.pideya.restaurantes.dto.PuntoDto;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** openrouteservice usa [longitud, latitud]: la conversión se hace solo aquí. */
@Component
class OpenRouteServiceMapas implements MapasService {

	private static final Logger LOG = LoggerFactory.getLogger(OpenRouteServiceMapas.class);

	private static final int MAXIMO_RESULTADOS = 5;

	private static final MediaType GEOJSON = MediaType.valueOf("application/geo+json");

	private final RestClient cliente;

	private final RestClient clienteRutas;

	private final Punto centro;

	OpenRouteServiceMapas(@Value("${pideya.mapas.url}") String url, @Value("${pideya.mapas.clave}") String clave,
			@Value("${pideya.mapas.espera}") Duration espera,
			@Value("${pideya.mapas.espera-ruta}") Duration esperaRuta,
			@Value("${pideya.mapas.centro.latitud}") double latitud,
			@Value("${pideya.mapas.centro.longitud}") double longitud) {
		this.cliente = cliente(url, clave, espera);
		this.clienteRutas = cliente(url, clave, esperaRuta);
		this.centro = new Punto(latitud, longitud);
	}

	private static RestClient cliente(String url, String clave, Duration espera) {
		JdkClientHttpRequestFactory conexiones = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(espera).build());
		conexiones.setReadTimeout(espera);
		return RestClient.builder()
				.baseUrl(url)
				.requestFactory(conexiones)
				.defaultHeader(HttpHeaders.AUTHORIZATION, clave)
				.build();
	}

	@Override
	public List<UbicacionResponse> buscar(String texto) {
		Busqueda busqueda = consultar(() -> cliente.get()
				.uri(uri -> uri.path("/pelias/v1/search")
						.queryParam("text", "{texto}")
						.queryParam("size", MAXIMO_RESULTADOS)
						.queryParam("boundary.country", "CO")
						.queryParam("focus.point.lat", centro.latitud())
						.queryParam("focus.point.lon", centro.longitud())
						.build(texto))
				.retrieve()
				.body(Busqueda.class));
		if (busqueda == null || busqueda.features() == null) {
			throw respuestaInesperada();
		}
		return busqueda.features().stream().map(this::ubicacion).toList();
	}

	@Override
	public List<Optional<BigDecimal>> distanciasDeRuta(List<Punto> origenes, Punto destino) {
		List<List<Double>> puntos = Stream.concat(origenes.stream(), Stream.of(destino))
				.map(this::coordenadas)
				.toList();
		List<String> indicesOrigen = IntStream.range(0, origenes.size()).mapToObj(String::valueOf).toList();
		PeticionMatriz peticion = new PeticionMatriz(puntos, indicesOrigen,
				List.of(String.valueOf(origenes.size())), List.of("distance"), "m");
		Matriz matriz = consultar(() -> cliente.post()
				.uri("/openrouteservice/v2/matrix/driving-car")
				.contentType(MediaType.APPLICATION_JSON)
				.body(peticion)
				.retrieve()
				.body(Matriz.class));
		if (matriz == null || matriz.distances() == null || matriz.distances().size() != origenes.size()
				|| matriz.distances().stream().anyMatch(fila -> fila == null || fila.size() != 1)) {
			throw respuestaInesperada();
		}
		return matriz.distances().stream().map(fila -> Optional.ofNullable(fila.getFirst())).toList();
	}

	@Override
	public List<Punto> ruta(Punto origen, Punto destino) {
		PeticionRuta peticion = new PeticionRuta(List.of(coordenadas(origen), coordenadas(destino)));
		Rutas rutas = consultar(() -> clienteRutas.post()
				.uri("/openrouteservice/v2/directions/driving-car/geojson")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(GEOJSON, MediaType.APPLICATION_JSON)
				.body(peticion)
				.retrieve()
				.body(Rutas.class));
		if (rutas == null || rutas.features() == null || rutas.features().isEmpty()) {
			throw respuestaInesperada();
		}
		Linea linea = rutas.features().getFirst().geometry();
		if (linea == null || linea.coordinates() == null || linea.coordinates().size() < 2
				|| linea.coordinates().stream().anyMatch(coordenadas -> coordenadas.size() < 2)) {
			throw respuestaInesperada();
		}
		return linea.coordinates().stream()
				.map(coordenadas -> new Punto(coordenadas.get(1), coordenadas.get(0)))
				.toList();
	}

	private List<Double> coordenadas(Punto punto) {
		return List.of(punto.longitud(), punto.latitud());
	}

	private UbicacionResponse ubicacion(Lugar lugar) {
		List<Double> coordenadas = lugar.geometry().coordinates();
		return new UbicacionResponse(lugar.properties().label(),
				new PuntoDto(coordenadas.get(1), coordenadas.get(0)));
	}

	/** El log no incluye el mensaje del error, porque puede traer la dirección o las coordenadas del cliente. */
	private <T> T consultar(Supplier<T> peticion) {
		try {
			return peticion.get();
		} catch (RestClientResponseException e) {
			LOG.warn("openrouteservice respondió HTTP {}", e.getStatusCode().value());
			throw noDisponible();
		} catch (RestClientException e) {
			LOG.warn("No se pudo consultar openrouteservice: {}", e.getMostSpecificCause().getClass().getSimpleName());
			throw noDisponible();
		}
	}

	private ServicioNoDisponibleException respuestaInesperada() {
		LOG.warn("openrouteservice respondió con un formato inesperado");
		return noDisponible();
	}

	private ServicioNoDisponibleException noDisponible() {
		return new ServicioNoDisponibleException(
				"El servicio de mapas no está disponible. Marca el punto en el mapa o intenta más tarde.");
	}

	private record Busqueda(List<Lugar> features) {
	}

	private record Lugar(Geometria geometry, Propiedades properties) {
	}

	private record Geometria(List<Double> coordinates) {
	}

	private record Propiedades(String label) {
	}

	private record PeticionMatriz(List<List<Double>> locations, List<String> sources, List<String> destinations,
			List<String> metrics, String units) {
	}

	private record Matriz(List<List<BigDecimal>> distances) {
	}

	private record PeticionRuta(List<List<Double>> coordinates) {
	}

	private record Rutas(List<Ruta> features) {
	}

	private record Ruta(Linea geometry) {
	}

	private record Linea(List<List<Double>> coordinates) {
	}

}
