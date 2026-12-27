# Plan: Pago y creación del pedido

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `R/` = `backend/src/main/resources/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | R/db/migration/V7__crear_pedidos_y_pagos.sql | Tablas `pedidos`, `lineas_pedido`, `cambios_estado_pedido` y `pagos`; columna `usos_cupon.pedido_id` |
| Crear | R/db/migration/V8__completar_pedidos.sql | Tiempo estimado y punto del restaurante en `pedidos` |
| Modificar | R/application.properties | `spring.mvc.log-resolved-exception=false` (ver "Datos de la tarjeta") y espera de la pasarela |
| Modificar | .env.example | Documentar `PASARELA_ESPERA` |
| Crear | B/pedidos/domain/Pedido.java, LineaPedido.java, CambioEstado.java, EstadoPedido.java, ContenidoPedido.java | Pedido, sus líneas, su registro de estados y la copia de lo comprado |
| Crear | B/pedidos/repository/PedidoRepository.java | Acceso a datos, con lectura bloqueante |
| Crear | B/pedidos/service/CompraService.java | Valida el carrito y coordina el pago, sin transacción |
| Crear | B/pedidos/service/PedidoService.java | Guarda, consulta y cobra el pedido, con transacción |
| Crear | B/pedidos/controller/PedidoController.java | Endpoints del cliente |
| Crear | B/pedidos/dto/PedidoRequest.java, PagoRequest.java, PedidoResponse.java, LineaPedidoResponse.java, CambioEstadoResponse.java | Entradas y salidas |
| Crear | B/pagos/domain/Pago.java, ResultadoPago.java | Un intento de pago y su resultado |
| Crear | B/pagos/repository/PagoRepository.java | Acceso a datos |
| Crear | B/pagos/service/PasarelaPagosService.java | Interfaz del servicio externo |
| Crear | B/pagos/service/PagoService.java | Llama a la pasarela y registra el intento |
| Crear | B/pagos/adapter/PasarelaSimulada.java | Decide según el número de la tarjeta |
| Crear | B/pagos/dto/TarjetaDto.java, RespuestaPasarela.java, PagoResponse.java | Datos hacia y desde la pasarela, y el intento |
| Crear | B/compartido/error/PagoRechazadoException.java | Rechazo de la pasarela |
| Modificar | B/compartido/error/ErroresHandler.java | Responder 402 a esa excepción |
| Modificar | B/tarifas/service/CuponService.java | `registrarUso`: bloquea, valida otra vez y guarda el uso |
| Modificar | B/tarifas/repository/CuponRepository.java, UsoCuponRepository.java | Bloqueo de la fila del cupón y conteo de usos |
| Modificar | B/tarifas/domain/UsoCupon.java | Constructor y pedido asociado |
| Modificar | B/tarifas/dto/CuponAplicadoDto.java | Agregar `id` |
| Modificar | B/carrito/dto/LineaCarritoResponse.java, B/carrito/service/CarritoService.java | Agregar `productoId` a la línea |
| Modificar | B/carrito/service/ResumenService.java | Decir que el restaurante no recibe pedidos cuando está suspendido |
| Crear | F/features/pedidos/pedidosApi.ts, PagoPage.tsx, ComprobantePage.tsx, pedidos.css | Pantallas de pago y comprobante |
| Modificar | F/features/carrito/ResumenPage.tsx | Botón "Continuar al pago" y aviso al volver porque algo cambió |
| Modificar | F/App.tsx | Rutas `/cliente/pedidos/:id/pago` y `/cliente/pedidos/:id` |
| Modificar | README.md | Tarjetas de prueba |

## Diseño

### API
| Método y ruta | Cuerpo | Respuestas |
|---|---|---|
| POST `/api/cliente/pedidos` | direccionId, total | 200 pedido sin pagar, 400, 404, 409, 503 |
| POST `/api/cliente/pedidos/{id}/pagos` | total, numero, titular, vencimiento, codigo | 200 pedido pagado, 400, 402 rechazado, 404, 409, 503 |
| GET `/api/cliente/pedidos/{id}` | | 200, 404 |

Todas devuelven además 401 y 403. Un pedido ajeno responde 404, igual que uno inexistente. El primer POST responde 200 y no 201 porque puede devolver el pedido sin pagar que ya existía.

### Datos
- **`pedidos`:** cliente, estado, y la copia de lo comprado: restaurante (id, nombre y punto), tiempo estimado, dirección (texto, indicaciones, latitud y longitud), distancia, subtotal, envío, descuento, cupón (id y código) y total. Conserva `direccion_id` con `ON DELETE SET NULL`, solo para recalcular antes de pagar.
- **`lineas_pedido`:** nombre, precio, cantidad, nota y `producto_id` con `ON DELETE SET NULL`.
- **`cambios_estado_pedido`:** pedido, estado y fecha. Se agrega una fila por cada cambio.
- **`pagos`:** pedido, valor, resultado (`APROBADO`, `RECHAZADO`, `SIN_RESPUESTA`), motivo, últimos 4 dígitos, número de aprobación y fecha.
- **`usos_cupon.pedido_id`:** único y opcional, porque los usos de ejemplo no tienen pedido. Servirá para devolver el cupón al cancelar.
- **Índices únicos parciales:** un solo pedido en `CREADO` por cliente y un solo pago `APROBADO` por pedido. Son la última barrera contra duplicados.
- `EstadoPedido` y los `CHECK` de la base tienen los siete estados de CLAUDE.md. Esta funcionalidad solo usa el paso de `CREADO` a `PAGADO`.
- **Devolución futura del cupón:** se hará eliminando su fila de `usos_cupon`. Eso libera a la vez el cupo, el cupón para ese cliente y el uso del pedido.

### Continuar al pago
1. Arma el resumen con `ResumenService`, que ya calcula cobertura, precios, cupón e impedimentos. La consulta a mapas queda fuera de toda transacción.
2. Rechaza con 409 y su motivo si el carrito está vacío, no hay cobertura, hay impedimentos o el total no es el que envió el cliente. Si no se pudo verificar la cobertura, responde 503.
3. Crea el pedido en `CREADO`, o actualiza el que el cliente tenía sin pagar.

### Pagar
`CompraService.pagar`, sin transacción:
1. Busca el pedido del cliente. Si ya está pagado, lo devuelve sin cobrar.
2. Valida el vencimiento con el `Clock`, en hora de Bogotá.
3. Repite los pasos 1 y 2 de "Continuar al pago". Si el carrito aparece vacío, vuelve a mirar el pedido: pudo pagarlo una petición simultánea.

`PedidoService.cobrar`, en una sola transacción:
4. Bloquea el pedido (`SELECT ... FOR UPDATE`). Si ya está pagado, lo devuelve: así la segunda petición espera y no cobra.
5. Compara el contenido recién calculado con la copia del pedido, que es lo que el cliente vio. Si algo difiere, 409.
6. Si hay un cupón que descuenta, bloquea su fila (`FOR NO KEY UPDATE`), cuenta los usos en una consulta posterior al bloqueo y lo valida otra vez. Si ya no sirve, 409 sin cobrar.
7. Cobra y registra el intento.
8. Si se aprueba: guarda el uso del cupón, pasa a `PAGADO` con su fecha y elimina el carrito. Si no, solo queda el intento.

El rechazo (402) y la falta de respuesta (503) se lanzan después de confirmar la transacción, para que el intento quede guardado.

**Orden de los bloqueos:** siempre primero el pedido y después el cupón. El bloqueo del cupón es `FOR NO KEY UPDATE` porque `FOR UPDATE` también frenaría a quien aplica ese cupón a su carrito, y podría producir un interbloqueo con el paso 8.

**Último cupón:** el segundo cliente espera en el paso 6 y, al continuar, ya ve el uso del primero. El conteo va en una consulta aparte porque la que espera el bloqueo usaría los datos anteriores.

### Pasarela
- `PasarelaPagosService` es una interfaz porque es un servicio externo. Si no responde, lanza `ServicioNoDisponibleException`.
- `PasarelaSimulada`: `4000 0000 0000 0002` rechazada por el banco, `4000 0000 0000 9995` fondos insuficientes, `4000 0000 0000 0408` no responde. Aprueba las demás.
- "No responde" espera lo que diga `PASARELA_ESPERA`, 3 segundos por defecto, y falla. Se interpreta como que no hubo cobro.

### Datos de la tarjeta
- Formato con Bean Validation: 16 dígitos (admite espacios), titular, `MM/AA` y código de 3 dígitos.
- Solo pasan a la base los últimos 4 dígitos. `PagoRequest` y `TarjetaDto` redefinen `toString` para no mostrar número ni código.
- DevTools activa un registro que escribe en el log los valores rechazados por validación. Con un número mal escrito, quedaría ahí. Por eso se apaga en `application.properties`.

### Frontend
- **Resumen:** "Continuar al pago" aparece solo si hay total y no hay impedimentos.
- **Pago:** detalle del pedido, total, formulario y tarjetas de prueba. Dos columnas en escritorio y una por debajo de 900 px. El botón se desactiva mientras envía.
  - 402 y 503: muestra el motivo y permite reintentar ahí mismo.
  - 409: vuelve al resumen, ya actualizado, con el motivo arriba.
  - Pedido ya pagado: lleva al comprobante.
- **Comprobante:** todos los datos de HU-03 y los estados con sus íconos. Si el pedido no está pagado, lo dice y enlaza al pago.
- Carga y error en ambas. Los datos de la tarjeta viven solo en el estado del formulario.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo: otro backend en el 8081 y los mapas simulados con `ORS_URL`.

| Historia | Cómo |
|---|---|
| HU-01 | API: aprobado; cambios posteriores de menú, tarifas y dirección; cada campo inválido; mes actual y anterior; cada impedimento, ocurrido antes de continuar y entre continuar y pagar; total distinto por precio, tarifa, cupón y dirección; dos pagos simultáneos y uno repetido; pedido y dirección ajenos; otros roles; búsqueda de los números de prueba en el log |
| HU-02 | API: rechazado, sin respuesta, los tres intentos en orden, reintento, cambio de carrito antes de reintentar, otra sesión |
| HU-03 | API y pantalla: comprobante, estados en orden, recarga, ajeno, inexistente, sin pagar |
| HU-04 | API: uso tras aprobar, sin uso tras rechazo, dos clientes simultáneos por el último cupón repetido varias veces, cupón desactivado entre continuar y pagar, cupón que no descuenta |

- Pantallas a 1280 y 360 px. Build del backend; lint, tipos y build del frontend.
- "El restaurante no ve pedidos sin pagar" se cumple porque aún no existe ninguna consulta de pedidos para restaurantes: se verifica que su rol recibe 403.
- Usa `cliente1`, `cliente2`, `restaurante1` y `admin` en la base local. Avisaré antes de empezar. Los pedidos, pagos y usos de cupón de la verificación quedarán en la base, porque la aplicación no permite borrarlos.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- **La pasarela se llama dentro de la transacción.** Es lo más simple y no deja cobros a medias. Durante la espera de 3 segundos, otro pago con el mismo cupón también espera. Con una pasarela real y lenta habría que separar la reserva del cobro.
- Si el cliente cambia el carrito en otra pestaña justo mientras se cobra, ese cambio se pierde al vaciarlo. El pedido y el cobro siguen siendo los que vio.
- La futura consulta de pedidos del restaurante debe excluir los que están en `CREADO`.
- Sin preguntas abiertas.
