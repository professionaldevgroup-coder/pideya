# Plan: Entrega y seguimiento

Rutas del backend relativas a `backend/src/main/java/com/juanfedevmaster/app/pideya/`, y del frontend a `frontend/src/`.

## Archivos

### Base de datos y configuración
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V10__crear_recorridos.sql` | Tabla `recorridos`: `pedido_id` (clave primaria), `velocidad_kmh` mayor que cero y `ruta` en JSONB, que puede ser nula |
| Modificar | `backend/src/main/resources/application.properties` | Aceleración, intervalo de envío y 3 hilos para las tareas programadas |
| Crear | `compartido/config/EntregaProperties.java` | Valores de `pideya.entrega`, validados al arrancar |
| Modificar | `PideyaApplication.java` | `@ConfigurationPropertiesScan` |
| Modificar | `compartido/config/SeguridadConfig.java` | Permitir el despacho interno `ASYNC` con el que termina una respuesta SSE. La petición ya se autorizó al entrar |
| Modificar | `tarifas/service/TiempoEntregaService.java` | Leer la velocidad de `EntregaProperties`, para que un valor inválido dé un error claro |

### Mapas
| Acción | Ruta | Para qué |
|---|---|---|
| Modificar | `direcciones/service/MapasService.java` | `ruta(origen, destino)`: los puntos de la ruta |
| Modificar | `direcciones/adapter/OpenRouteServiceMapas.java` | Consultar `/directions/driving-car/geojson` y convertir `[lng, lat]` |

### Pedidos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `pedidos/domain/Recorrido.java` | Velocidad y ruta con las que salió el pedido |
| Crear | `pedidos/repository/RecorridoRepository.java` | |
| Crear | `pedidos/dto/RecorridoDto.java` | Lo que necesita el seguimiento: pedido, estado, hora de salida, distancia, velocidad, los dos puntos y la ruta |
| Crear | `pedidos/service/DespachoService.java` | Sin transacción: valida, consulta la ruta y despacha |
| Crear | `pedidos/service/RecorridoService.java` | Consultar el recorrido propio, listar los que están en camino y entregar |
| Modificar | `pedidos/service/PedidoRestauranteService.java` | Revisar si se puede despachar, y guardar el recorrido al despachar |
| Modificar | `pedidos/domain/Pedido.java` | `entregar`, y la hora de despacho |
| Modificar | `pedidos/repository/PedidoRepository.java` | Pedidos en camino con su recorrido, en una sola consulta y sin la ruta |
| Modificar | `pedidos/controller/PedidoRestauranteController.java` | Usar `DespachoService` y actualizar la descripción en Swagger |

### Seguimiento
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `seguimiento/controller/SeguimientoController.java` | `GET /api/cliente/pedidos/{id}/seguimientos`, en `text/event-stream` |
| Crear | `seguimiento/dto/InicioSeguimientoResponse.java` | Restaurante, destino y ruta. La ruta es nula si no se pudo obtener |
| Crear | `seguimiento/dto/PosicionResponse.java` | Estado, punto de la moto (nulo sin ruta) y segundos restantes |
| Crear | `seguimiento/service/SimuladorEntregaService.java` | Solo calcula, con el `Clock`: si llegó, segundos restantes y posición |
| Crear | `seguimiento/service/EntregaAutomaticaService.java` | Tarea que entrega los pedidos cuya moto llegó |
| Crear | `seguimiento/service/SeguimientoService.java` | Conexiones abiertas y envío periódico |

### Frontend
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `features/seguimiento/seguimientoApi.ts` | Abrir el `EventSource` y validar lo que llega |
| Crear | `features/seguimiento/useSeguimiento.ts` | Último dato, reconexión y cierre |
| Crear | `features/seguimiento/Seguimiento.tsx` | Estado y tiempo en texto, avisos y mapa |
| Crear | `features/seguimiento/MapaSeguimiento.tsx` | Ruta, restaurante, destino y moto, con los íconos que ya existen |
| Crear | `features/seguimiento/seguimiento.css` | |
| Modificar | `features/pedidos/ComprobantePage.tsx` | Mostrar el seguimiento a todo el ancho, solo en `EN_CAMINO` |

### Documentación
| Acción | Ruta | Para qué |
|---|---|---|
| Modificar | `.env.example` | `MOTO_ACELERACION=10` y `MOTO_ENVIO_POSICION=2s`, y aclarar `MOTO_VELOCIDAD_KMH` |
| Modificar | `CLAUDE.md` | Quitar "simulación" de lo que gestiona el administrador, y decir que la velocidad se configura con variables de entorno |
| Modificar | `README.md` | Lo mismo en Administración y en Valores iniciales. En el diagrama de componentes, el simulador usa Pedidos en lugar de los repositorios |

## Diseño

**Dependencias.** `seguimiento` usa los servicios de `pedidos`, y `pedidos` no conoce `seguimiento`. Por eso la ruta y la velocidad se guardan en `pedidos`.

**Despacho.**
1. Se valida que el pedido sea del restaurante y esté en preparación.
2. Se consulta la ruta, fuera de la transacción para no retener una conexión a la base. Si falla o no hay ruta, se sigue sin ella.
3. En una transacción se bloquea el pedido, se valida otra vez, pasa a En camino y se guarda el recorrido.

Con el servicio de mapas caído, el botón de despachar tarda hasta 5 segundos, que es la espera ya configurada.

**Cálculo.**
- Duración = distancia guardada en el pedido ÷ (velocidad × aceleración), haya ruta o no.
- Llegó cuando el tiempo transcurrido es igual o mayor que la duración.
- Los segundos restantes se redondean hacia arriba: solo son 0 cuando ya llegó.
- La posición es la fracción de tiempo aplicada al largo de la ruta, limitada entre el primer punto y el último.
- Un pedido sin fila en `recorridos`, anterior a esta funcionalidad, usa la velocidad configurada y no tiene ruta.

**Entrega.** Cada 2 segundos, una tarea busca los pedidos en camino que ya llegaron. Cada uno se entrega en su propia transacción, con el pedido bloqueado y solo si sigue en camino. Además, `cambios_estado_pedido` ya impide repetir un estado. No depende de las conexiones abiertas.

**Conexión.**
- Al abrir, un pedido ajeno o inexistente responde 404. Uno propio que no está en camino ni entregado responde 409 con `estadoActual`.
- Primero se envía `inicio`, con la ruta, y enseguida `posicion`, que se repite cada 2 segundos. La ruta viaja una vez por conexión.
- Durante el recorrido no se consulta la base: la posición se calcula con lo leído al abrir. Cuando la moto llega se consulta el estado y, si ya está entregado, se envía el último evento y se cierra.
- Al apagar el backend se cierran las conexiones, para no demorar el apagado.

**Pantalla.**
- Cualquier error, o 10 segundos sin recibir datos, cierra la conexión y la abre de nuevo a los 3 segundos. Se conserva lo último mostrado, con el aviso. La reconexión propia del navegador no basta, porque se rinde si recibe un error HTTP, como cuando el backend se reinicia detrás del proxy de Vite.
- El último evento detiene la reconexión y recarga el pedido. Salir de la página cierra la conexión.
- La consulta del pedido cada 10 segundos se mantiene: muestra el estado aunque el envío en vivo falle, y detecta la sesión vencida.
- Si fallan las imágenes del mapa, se muestra un aviso, y la ruta y la moto se siguen viendo sobre el fondo vacío.

**Configuración.** Velocidad y aceleración deben ser mayores que cero, y el intervalo de envío, de 1 a 5 segundos, para no chocar con los 10 segundos anteriores. Un valor inválido impide arrancar y el error nombra la propiedad. `MOTO_VELOCIDAD_KMH` también cambia el tiempo estimado del resumen, como hasta ahora; `MOTO_ACELERACION`, no.

## Verificación por criterio
Sin pruebas automatizadas, por la regla de CLAUDE.md. Backend en el 8081, PostgreSQL local y mapas simulados fuera del repositorio.

| Historia | Cómo se verifica |
|---|---|
| HU-01 | Despacho y lectura del SSE: posición contra la ruta en cada envío, dos conexiones a la vez, estados sin mapa, y 404, 403 y 401. Respuesta del restaurante sin dirección ni posición |
| HU-02 | Segundos restantes contra la hora de despacho. Texto en Chrome sin ventana, a 1280 y 360 px |
| HU-03 | Entrega sin conexiones abiertas, con y sin ruta, y tras apagar y arrancar. Fila única de Entregado por pedido. El límite exacto y el fallo de un pedido, con un programa temporal fuera del repositorio que usa un reloj fijo |
| HU-04 | Recarga y segunda pestaña, reinicio del backend a mitad de la ruta, cierre al entregar y al salir. Conteo de consultas de ruta en el servicio simulado |
| HU-05 | Bloqueo de las imágenes de OpenStreetMap, y servicio de rutas con error, sin respuesta y sin ruta. Bloqueo del SSE con la API disponible |
| HU-06 | Arranque con 20 veces, con 60 km/h y con valores inválidos. Cambio de velocidad a mitad de un recorrido |

Aparte, un despacho con el openrouteservice real, para confirmar el formato de la respuesta.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- **V10 y pedidos en camino:** al arrancar por primera vez se crea la tabla y se entregan los pedidos que ya estaban en camino. No se puede deshacer.
- **404 y 403:** otro cliente recibe 404. Un restaurante o un administrador recibe 403, porque la ruta es de cliente, igual que en el resto de la API. No revela si el pedido existe.
- **Dos despachos a la vez** pueden consultar la ruta dos veces, pero solo uno se aplica y guarda la suya.
- **Muchas pestañas:** el navegador admite 6 conexiones por sitio con HTTP/1.1. Con 6 seguimientos abiertos en el mismo navegador, las demás peticiones esperan.
- **Sesión cerrada en otra pestaña:** una conexión ya abierta sigue recibiendo la posición hasta que la página detecta el cierre, en 10 segundos o menos, o hasta la entrega si no es la página quien la abrió.
- Los cambios de la gestión del pedido siguen sin commit en esta rama, y esta funcionalidad modifica algunos de los mismos archivos.
