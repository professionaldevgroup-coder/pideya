# Plan: Direcciones, cobertura y tarifas de envío

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `R/` = `backend/src/main/resources/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | R/db/migration/V4__crear_direcciones_y_tarifas.sql | Tablas `direcciones`, `distancias_ruta` y `tarifas`, con los valores iniciales de esta última |
| Crear | R/db/datos-ejemplo/R__usuarios_ejemplo_direcciones.sql | Dos direcciones de cliente1 y una de cliente2 |
| Crear | B/direcciones/domain/{Punto, Direccion, DistanciaRuta, DistanciaRutaId, EstadoCobertura}.java | Coordenadas con la distancia en línea recta, dirección, distancia guardada y resultado |
| Crear | B/direcciones/repository/{Direccion, DistanciaRuta}Repository.java | Acceso a datos |
| Crear | B/direcciones/service/DireccionService.java | Búsqueda, alta, edición, borrado y principal |
| Crear | B/direcciones/service/CoberturaService.java | Cobertura de una dirección para una lista de restaurantes |
| Crear | B/direcciones/service/MapasService.java | Interfaz del servicio externo: buscar una dirección y obtener distancias de ruta |
| Crear | B/direcciones/adapter/OpenRouteServiceMapas.java | Implementación con openrouteservice. Único lugar que convierte `[lng, lat]` |
| Crear | B/direcciones/controller/DireccionController.java | Endpoints del cliente y Swagger |
| Crear | B/direcciones/dto/*.java | Entradas y salidas, con validaciones |
| Crear | B/tarifas/domain/Tarifas.java, B/tarifas/repository/TarifasRepository.java | Configuración, en una sola fila |
| Crear | B/tarifas/service/ConfiguracionTarifasService.java | Consultar y guardar la configuración |
| Crear | B/tarifas/service/TarifaService.java | Cálculo puro de cobertura y costo |
| Crear | B/tarifas/controller/TarifasController.java, B/tarifas/dto/TarifasDto.java | Endpoints del administrador |
| Crear | B/compartido/error/ServicioNoDisponibleException.java | Respuesta 503 |
| Modificar | B/compartido/error/ErroresHandler.java | Manejar el 503 |
| Modificar | B/restaurantes/service/RestauranteService.java, repository/RestauranteRepository.java | Listar los restaurantes activos con su punto |
| Crear | B/restaurantes/dto/RestauranteActivoDto.java | `id`, `nombre` y `punto` |
| Modificar | R/application.properties | URL, clave, espera y centro de búsqueda de openrouteservice |
| Crear | F/features/direcciones/{direccionesApi.ts, DireccionesPage.tsx, FormularioDireccion.tsx, Cobertura.tsx} | Pantalla del cliente |
| Crear | F/features/tarifas/{tarifasApi.ts, TarifasPage.tsx} | Pantalla del administrador |
| Crear | F/api/lectura.ts | Validadores de respuestas que hoy están dentro de `restaurantesApi.ts`, para no duplicarlos |
| Modificar | F/features/restaurantes/restaurantesApi.ts | Usar `lectura.ts` |
| Modificar | F/features/restaurantes/MapaPunto.tsx | Recibir el ícono, para usar también el del cliente |
| Modificar | F/features/acceso/Encabezado.tsx | Enlaces "Mis direcciones" (cliente) y "Tarifas" (administrador) |
| Modificar | F/api/http.ts | Mostrar el mensaje de la API en un 503, que ya es apto para el usuario |
| Modificar | F/App.tsx | Rutas `/cliente/direcciones` y `/administracion/tarifas` |
| Modificar | .env.example | `ORS_URL`, la URL base de openrouteservice, con `https://api.heigit.org` por defecto |
| Modificar | CLAUDE.md | Una línea en "Mapas" con la ruta de matriz: `/openrouteservice/v2/matrix/driving-car` |

No cambian `SeguridadConfig` (los prefijos ya validan el rol) ni las migraciones existentes.

## Diseño

### Endpoints
| Método y ruta | Uso |
|---|---|
| POST `/api/cliente/ubicaciones` | Busca una dirección. Hasta 5 resultados con texto y punto. Es POST para que la dirección no quede en la URL ni en los logs de acceso |
| GET, POST `/api/cliente/direcciones` | Listar y crear |
| PUT, DELETE `/api/cliente/direcciones/{id}` | Editar y eliminar |
| PUT `/api/cliente/direcciones/{id}/principal` | Marcar como principal |
| GET `/api/cliente/direcciones/{id}/coberturas` | Cobertura de todos los restaurantes activos |
| GET, PUT `/api/administracion/tarifas/actual` | Consultar y guardar la configuración |

### Cobertura
`CoberturaService.calcular(direccion, restaurantes)` devuelve un resultado por restaurante. El endpoint le pasa los activos; el catálogo le pasará los suyos. Pasos:

1. **Descartar:** si la línea recta (haversine, en `Punto`) supera la cobertura máxima más 700 m, `SIN_COBERTURA` sin distancia. No se consulta nada más. El margen es una constante con nombre: openrouteservice ajusta cada punto a una vía a 350 m como máximo.
2. **Usar lo guardado:** si hay una distancia para esa dirección y ese restaurante, y los dos puntos con que se calculó son los actuales, se usa.
3. **Pedir lo que falta:** una sola petición a la matriz, con todos los restaurantes que faltan como orígenes y la dirección como destino. Se guarda el resultado. Si no falta ninguno, no hay petición.
4. **Decidir:** `TarifaService` recibe la distancia de ruta y la configuración vigente, y devuelve el costo o que no hay cobertura.

| Estado | Cuándo | Distancia | Costo |
|---|---|---|---|
| `CON_COBERTURA` | Ruta menor o igual a la cobertura máxima | Sí | Sí |
| `SIN_COBERTURA` | Ruta mayor, o línea recta mayor que la cobertura más el margen | Solo si se conoce la ruta | No |
| `SIN_RUTA` | openrouteservice respondió que no hay ruta | No | No |
| `SIN_VERIFICAR` | openrouteservice falló y no hay distancia guardada | No | No |

La respuesta es 200 aunque algún restaurante quede en `SIN_VERIFICAR`, para no perder los demás. Ese estado no se guarda: la siguiente consulta lo intenta otra vez.

- **Distancia guardada con sus puntos:** cada fila guarda las coordenadas usadas. Si alguno de los dos puntos cambia, la fila deja de coincidir y se recalcula. Así `restaurantes` no tiene que avisar a `direcciones`. Cambiar el nombre o el texto no recalcula nada.
- **Tarifas:** no se guarda el costo ni el estado, solo la distancia. Un cambio del administrador aplica de inmediato.
- **Transacciones:** la petición externa se hace fuera de una transacción, para no retener una conexión. Si dos consultas guardan la misma distancia a la vez, se ignora el choque.

### Tarifa
`TarifaService` no accede a la base ni a servicios externos. Con la distancia en metros, sin redondear, y `BigDecimal`: si supera la cobertura, no hay costo; si no supera la distancia base, tarifa base; si la supera, tarifa base más la adicional por cada km o fracción.

### Direcciones
- **Propietario:** el cliente sale de la sesión. Se busca por `id` y `usuarioId`; si no coinciden, 404.
- **Principal:** la primera lo es. Al eliminar la principal, pasa a serlo la más antigua. Un índice único parcial impide que haya dos. Un choque simultáneo responde 409 y pide reintentar.
- **Punto confirmado:** el formulario no deja guardar hasta pulsar "Confirmar punto", y mover el punto o buscar de nuevo quita la confirmación. La API exige el punto, pero no puede saber si se confirmó.
- **Textos:** se quitan los espacios de los extremos antes de validar la longitud.

### openrouteservice
- Cliente `RestClient` de Spring, ya incluido en `spring-web`, con espera máxima de 5 segundos configurable.
- Búsqueda: `/pelias/v1/search`, con `size=5`, `boundary.country=CO` y preferencia por Medellín.
- Distancias: `/openrouteservice/v2/matrix/driving-car`, métrica `distance`, en metros. Un `null` significa que no hay ruta. Sirve igual para uno o varios restaurantes, así que aquí no se usa `directions`.
- La clave va en la cabecera `Authorization`, no en la URL. Sin clave, tiempo agotado, cuota superada o respuesta inesperada se tratan como fallo.
- El log registra el tipo de fallo y el código HTTP, nunca la dirección, las coordenadas ni la clave.

### Frontend
- **Mis direcciones:** lista, formulario con mapa y, en cada dirección, "Ver cobertura" con la lista mínima de restaurantes.
- El mapa se centra al elegir un resultado y usa el ícono `marcador-cliente.png`.
- Pantallas con carga, error y vacío. Eliminar pide confirmación. La distancia llega en km desde la API y se muestra con hasta 3 decimales.

## Columnas de V4

### `direcciones`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| id | BIGINT identity | No | PK |
| usuario_id | BIGINT | No | FK `usuarios(id)` |
| nombre | VARCHAR(50) | No | |
| direccion | VARCHAR(200) | No | |
| indicaciones | VARCHAR(200) | Sí | |
| latitud | DOUBLE PRECISION | No | CHECK entre -90 y 90 |
| longitud | DOUBLE PRECISION | No | CHECK entre -180 y 180 |
| principal | BOOLEAN | No | por defecto `FALSE` |

Índice único (`usuario_id`, `lower(nombre)`) e índice único sobre `usuario_id` donde `principal` es verdadero.

### `distancias_ruta`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| direccion_id | BIGINT | No | FK `direcciones(id)`, borrado en cascada |
| restaurante_id | BIGINT | No | FK `restaurantes(id)` |
| direccion_latitud, direccion_longitud | DOUBLE PRECISION | No | Punto de la dirección usado en el cálculo |
| restaurante_latitud, restaurante_longitud | DOUBLE PRECISION | No | Punto del restaurante usado en el cálculo |
| metros | NUMERIC | Sí | CHECK mayor o igual a 0. Nulo significa que no hay ruta |

PK (`direccion_id`, `restaurante_id`). `metros` no tiene escala fija para no redondear la distancia.

### `tarifas`
| Columna | Tipo | Nulo | Inicial | Reglas |
|---|---|---|---|---|
| id | INTEGER | No | 1 | PK, CHECK igual a 1: una sola fila |
| tarifa_base | NUMERIC(12,0) | No | 3000 | CHECK entre 0 y 1.000.000 |
| distancia_base_km | NUMERIC(4,1) | No | 2 | CHECK entre 0,1 y 100 |
| tarifa_adicional | NUMERIC(12,0) | No | 1000 | CHECK entre 0 y 1.000.000 |
| cobertura_maxima_km | NUMERIC(4,1) | No | 8 | CHECK entre 0,1 y 100, y mayor o igual a la distancia base |

## Datos de ejemplo
| Cliente | Dirección | Punto aproximado | Cobertura |
|---|---|---|---|
| cliente1 | Casa (principal) | Entre Laureles y El Poblado, Medellín | Con los dos restaurantes de ejemplo |
| cliente1 | Casa de los papás | Parque de Bello | Sin ninguno |
| cliente2 | Apartamento (principal) | El Poblado, Medellín | Al menos con Arepas La Trasnochada |

El punto definitivo de las que tienen cobertura se ajusta con la distancia real que devuelva openrouteservice. El nombre del archivo lo ordena después del de usuarios.

## Pruebas por criterio
CLAUDE.md prohíbe las pruebas automatizadas, así que esta tabla las reemplaza. Se verifica por API con la aplicación corriendo en el puerto 8081, y al final pasan el build del backend y el lint y build del frontend.

| Historia | Cómo |
|---|---|
| HU-01 | Búsqueda real, texto inválido, sin resultados, otros roles y visitante. Fallos con el servicio simulado |
| HU-02, HU-03 | Como cliente1: alta, límites, repetidas, edición, principal, borrado de la principal. Como cliente2: acceso cruzado responde 404 |
| HU-04 | Como admin: valores iniciales, límites, cobertura menor que la base, otros roles. Al final se restauran los valores iniciales |
| HU-05 | Con openrouteservice real: con cobertura, sin cobertura por línea recta y por ruta. Con el simulado: distancias exactas de la tabla de costos, sin ruta, tiempo agotado, errores y número de peticiones |
| HU-06 | Arranque con perfil `local` y reinicio sin duplicados |

El **servicio simulado** es un script desechable en la carpeta temporal, fuera del repositorio. Imita las dos rutas de openrouteservice, devuelve la distancia que se le pida y cuenta las peticiones. Se usa con `ORS_URL` solo en ese arranque, y se borra al terminar. Es necesario porque el servicio real no permite provocar 2,001 km exactos ni un fallo.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- **Desviación de lo aprobado:** HU-05 decía elegir un restaurante a la vez. Propongo mostrar todos los activos: es menos código (sin selector ni endpoint de lista) y permite verificar la petición única a la matriz. `01-historias.md` ya lo refleja.
- **Matriz y ruta:** el seguimiento usará `directions` y su distancia podría variar un poco frente a la de la matriz. El pedido deberá cobrar con la distancia que se le mostró al cliente.
- **Por confirmar con el servicio real:** que la búsqueda acepte la clave en la cabecera, y qué responde la matriz si la dirección está lejos de toda vía (`null` o error 6010). Si la búsqueda solo la acepta en la URL, se envía así y se cuida que no llegue a los logs.
- **Clave:** no puedo leer `.env`. Si `ORS_API_KEY` falta o no sirve, lo sabré al arrancar, y lo que dependa del servicio real quedará en `problemas.md`.
- **V4** se revisa completa antes de arrancar; después de aplicarla, cualquier cambio de esquema va en una migración nueva.
- No tengo navegador: el mapa y los formularios quedarían sin verificar visualmente.
