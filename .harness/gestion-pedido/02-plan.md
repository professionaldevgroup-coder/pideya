# Plan: Gestión del pedido

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `R/` = `backend/src/main/resources/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | R/db/migration/V9__cancelacion_y_reembolsos.sql | Quién canceló y por qué en `pedidos`; tabla `reembolsos`; índice por restaurante |
| Modificar | R/application.properties, .env.example | `TIEMPO_RESPUESTA` (5m) y `REVISION_PEDIDOS` (5s) |
| Crear | B/compartido/config/TareasConfig.java | Activar las tareas programadas |
| Crear | B/compartido/error/EstadoCambiadoException.java | Rechazo por el estado actual |
| Modificar | B/compartido/error/ErroresHandler.java | Responder 409 con `estadoActual` a esa excepción |
| Modificar | B/pedidos/domain/EstadoPedido.java | Tabla de transiciones permitidas |
| Modificar | B/pedidos/domain/Pedido.java | Aceptar, preparar, despachar y cancelar; hora del pago |
| Crear | B/pedidos/domain/ResponsableCancelacion.java | `CLIENTE`, `RESTAURANTE`, `SISTEMA` |
| Modificar | B/pedidos/repository/PedidoRepository.java | Consultas por restaurante y pedidos vencidos |
| Crear | B/pedidos/service/PlazoRespuestaService.java | Única regla del plazo: límite, tiempo restante y si venció |
| Crear | B/pedidos/service/CancelacionService.java | Cancelar, reembolsar y devolver el cupón en una transacción |
| Crear | B/pedidos/service/PedidoRestauranteService.java | Consultar, aceptar, rechazar, preparar y despachar |
| Crear | B/pedidos/service/RechazoAutomaticoService.java | Tarea que cancela los pedidos vencidos |
| Modificar | B/pedidos/service/PedidoService.java | Cancelación por el cliente; reembolso y cancelación en la respuesta |
| Modificar | B/pedidos/service/CompraService.java | No pagar un pedido cancelado |
| Crear | B/pedidos/controller/PedidoRestauranteController.java | Endpoints del restaurante |
| Modificar | B/pedidos/controller/PedidoController.java | Endpoint de cancelación |
| Crear | B/pedidos/dto/PedidosRestauranteResponse.java, PedidoRestauranteResponse.java, AccionRestaurante.java, RechazoRequest.java, CancelacionRequest.java, CancelacionResponse.java | Entradas y salidas |
| Modificar | B/pedidos/dto/PedidoResponse.java | `cancelable`, `cancelacion` y `reembolso` |
| Crear | B/pagos/domain/Reembolso.java, B/pagos/repository/ReembolsoRepository.java, B/pagos/dto/ReembolsoResponse.java | El reembolso |
| Modificar | B/pagos/service/PasarelaPagosService.java, PagoService.java, B/pagos/adapter/PasarelaSimulada.java | Reembolsar |
| Modificar | B/tarifas/service/CuponService.java, B/tarifas/repository/UsoCuponRepository.java | `devolverUso`: elimina el uso del pedido |
| Modificar | B/restaurantes/service/RestauranteService.java | Id del restaurante de la sesión, para el módulo de pedidos |
| Crear | F/features/pedidos/PedidosRestaurantePage.tsx, PedidoRecibido.tsx, pedidosRestauranteApi.ts | Pantalla del restaurante |
| Modificar | F/features/pedidos/ComprobantePage.tsx, pedidosApi.ts, pedidos.css | Cancelar, ver quién canceló, el motivo y el reembolso |
| Modificar | F/features/restaurantes/useDatos.ts | Actualización periódica opcional |
| Modificar | F/App.tsx, F/compartido/Layout.tsx | Ruta `/restaurante/pedidos` y enlace "Pedidos" en el menú del restaurante |

## Diseño

### API
| Método y ruta | Cuerpo | Respuestas |
|---|---|---|
| GET `/api/restaurante/pedidos` | | 200 `porAtender` y `terminados`, 404 sin restaurante |
| GET `/api/restaurante/pedidos/{id}` | | 200, 404 |
| POST `/api/restaurante/pedidos/{id}/aceptaciones` | | 200, 404, 409 |
| POST `/api/restaurante/pedidos/{id}/rechazos` | motivo | 200, 400, 404, 409, 503 |
| POST `/api/restaurante/pedidos/{id}/preparaciones` | | 200, 404, 409 |
| POST `/api/restaurante/pedidos/{id}/despachos` | | 200, 404, 409 |
| POST `/api/cliente/pedidos/{id}/cancelaciones` | estado que vio el cliente | 200, 400, 404, 409, 503 |

Todas devuelven además 401 y 403. Las acciones responden el pedido actualizado. El 409 incluye `estadoActual`.

- La API entrega las `acciones` que el restaurante puede hacer y si el pedido es `cancelable`: el frontend no lo decide.
- El tiempo restante llega en segundos, para que no dependa del reloj del navegador.
- `terminados` trae los últimos 50, porque la lista se consulta cada 10 segundos.

### Datos
- **`pedidos`:** `cancelado_por` y `motivo_cancelacion` (200). Los `CHECK` exigen responsable solo si está cancelado, y motivo solo si canceló el restaurante.
- **`reembolsos`:** `pedido_id` **único**, valor, número de aprobación y fecha. Esa restricción impide un segundo reembolso.
- No se guarda el límite de respuesta: se calcula con la hora del cambio a `PAGADO`.

### Transiciones
- `EstadoPedido` contiene la tabla de CLAUDE.md y `Pedido` rechaza cualquier otra.
- El servicio valida además quién la pide: el restaurante solo rechaza desde `PAGADO`, y solo el cliente cancela desde `ACEPTADO`.
- Toda acción bloquea primero la fila del pedido (`findConBloqueo…`) y después valida estado y plazo. La segunda espera, ve el estado nuevo y recibe 409.
- **Aceptar y cancelar a la vez:** la tabla permite cancelar un pedido aceptado, así que el bloqueo solo no basta para que se aplique una sola. Por eso la cancelación envía el estado que el cliente vio: si ya cambió, responde 409 con el actual, y el cliente decide si lo cancela de nuevo.

### Plazo
- Vencido significa `ahora >= pago + 5 minutos`: a los 4:59 se acepta, a los 5:00 no. Aceptar y rechazar lo comprueban con el `Clock`, sin depender de la tarea.
- Si venció y la tarea no ha pasado, el 409 dice que se agotó el tiempo y `estadoActual` es `PAGADO`.
- El cliente sí puede cancelar en ese intervalo.
- La tarea corre al arrancar y cada 5 segundos. Cancela cada pedido en su propia transacción: si uno falla, lo registra en el log sin datos personales, sigue con los demás y lo reintenta en la siguiente vuelta.

### Cancelación
`CancelacionService.cancelar`, en una sola transacción y con el pedido ya bloqueado:
1. Cambia el estado y guarda responsable, motivo y hora.
2. Si estaba pagado, elimina el uso del cupón, si lo tenía.
3. Si estaba pagado, pide el reembolso a la pasarela y lo guarda. Va de último, para no reembolsar si algo anterior falla.

Cualquier fallo deshace los tres. Si el pedido estaba en `CREADO`, solo se ejecuta el paso 1. El orden de los bloqueos sigue siendo pedido y después cupón.

### Pedidos sin pagar
Para el restaurante solo existen los pedidos con un cambio a `PAGADO` en su historial. Eso excluye los que están en `CREADO` y también los que se cancelaron sin pagar, tanto en la lista como al consultar o cambiar uno por su número (404).

### Restaurante cerrado o suspendido
La consulta y las acciones no miran horario ni estado del restaurante, y su cuenta conserva el acceso.

### Frontend
- **`useDatos`** recibe un intervalo opcional. Vuelve a consultar 10 segundos después de cada respuesta y se detiene al salir o si no hay sesión.
- **Pedidos del restaurante:** "Por atender" y "Terminados". Cada tarjeta muestra número, estado con ícono, hora del pago, cuenta regresiva, productos con sus notas, total y botones. Rechazar abre un campo obligatorio para el motivo.
- **Página del pedido:** se actualiza sola. Muestra el botón de cancelar con confirmación, quién canceló, el motivo y el reembolso.
- Un 409 muestra el motivo arriba y recarga los datos. Si falla una actualización, se avisa sin ocultar lo que ya se veía.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo: backend en el 8081, mapas simulados con `ORS_URL`, y otros valores de `TIEMPO_RESPUESTA` y `REVISION_PEDIDOS` cuando haga falta.

| Caso | Historia | Cómo |
|---|---|---|
| 1. Plazo exacto | HU-04 | Con 5 minutos y la tarea detenida (`REVISION_PEDIDOS=1h`): aceptar a los 4:59 y a los 5:00, y rechazar a los 5:00. Repetir con otro plazo |
| 2. Dos acciones a la vez | HU-05 | Rondas simultáneas de aceptar con cancelar, rechazar con cancelar, dos cancelaciones, y aceptar cerca del límite con la tarea activa: una 200 y la otra 409 con `estadoActual` |
| 3. Un solo reembolso | HU-03, HU-05 | Cancelar y rechazar varias veces: un reembolso. La restricción se comprueba en la copia temporal, intentando guardar un segundo |
| 4. Todo o nada | HU-05 | En una copia temporal fuera del repositorio, con una pasarela que falla al reembolsar: el pedido sigue pagado y el cupón usado. Allí también se comprueba que un pedido con problemas no detiene a los demás |
| 5. Cancelar sin pagar | HU-05 | Sin reembolso, usos del cupón iguales, carrito intacto, invisible para el restaurante, y pagarlo responde 409 |
| 6. Motivo y responsable | HU-03 a HU-05 | Motivo vacío, con espacios, de 200 y de 201 caracteres. Las tres causas vistas por el cliente |
| 7. Lista | HU-01 | Orden, notas, tiempo restante, terminados aparte y lista vacía |
| 8. Pedido de otro | HU-01, HU-05 | `restaurante2` y `cliente2` sobre pedidos ajenos: 404 en todas las rutas y sin cambios. Otros roles: 403 |
| 9. Cerrado o suspendido | HU-02 | Con el restaurante cerrado y luego suspendido: aceptar, rechazar, preparar y despachar |
| 10. Actualización sola | HU-01, HU-02 | En el navegador, sin recargar, con el cambio hecho por la API |

Además: cada transición que no está en la tabla, cupón vencido o desactivado antes de cancelar, arranque con pedidos ya vencidos, pantallas a 1280 y 360 px, build del backend, y lint, tipos y build del frontend.

- Usa `cliente1`, `cliente2`, `restaurante1`, `restaurante2` y `admin` en la base local, unos 20 minutos, sobre todo por las esperas de 5 minutos. El horario y el estado de los restaurantes se restauran al final. Los pedidos, reembolsos y cupones creados quedarán en la base.
- El primer arranque cancela los pedidos pagados que ya existen, como se aprobó. Ese es el caso de "la aplicación estuvo apagada".
- Antes de poner la V9 se comprueba que el 8080 esté libre.

## Dependencias nuevas
Ninguna. Las tareas programadas vienen con Spring.

## Riesgos y preguntas abiertas
- **Pregunta: ¿la actualización automática cuenta como actividad de la sesión?** Con una consulta cada 10 segundos, la sesión no expira mientras esas páginas estén abiertas, y CLAUDE.md dice 30 minutos sin actividad. **Recomendación:** aceptarlo, porque el restaurante necesita la lista abierta para responder en 5 minutos. La alternativa es marcar esas consultas y medir la actividad aparte, lo que cambia el manejo de sesión de toda la aplicación.
- El reembolso se pide dentro de la transacción. Con la pasarela simulada no hay riesgo. Con una real, un fallo al confirmar la transacción dejaría un reembolso sin registrar.
- Un pedido despachado se queda en En camino hasta que exista el seguimiento.
