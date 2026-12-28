# Implementación: Notificaciones dentro de la aplicación

## Estado
HU-01 a HU-04 implementadas según `02-plan.md`. Sin commit.

## Verificaciones
Build del backend, lint y build del frontend pasan. No hay pruebas automatizadas (CLAUDE.md).

Con la aplicación corriendo, sobre la base `pideya` (API y Chrome sin interfaz):

- Avisos por cada estado y las tres cancelaciones; sin avisos en pago rechazado, acción repetida (409) y estado viejo (409).
- Restaurante: pedido nuevo, cancelación del cliente (pagado y aceptado) y vencimiento; nada por sus propias acciones.
- Dos pedidos vencidos a la vez y dos entregas a la vez: cada uno con sus avisos.
- Privacidad: 404 con avisos ajenos, 403 para el administrador, 401 sin sesión, `restaurante2` sin avisos.
- Paginación (10, 10, 4), orden, marcar una y todas, se conserva al volver a entrar.
- Contador: sube sin recargar, "99+" (respuesta simulada en el navegador), oculto en cero, visible a 360 px.
- Pantalla del pedido del restaurante: sin nombre, dirección ni tarjeta del cliente.

## Prueba de expiración (`SESION_EXPIRACION=30s`)

| Caso | Resultado |
|---|---|
| Cliente inactivo en el carrito, contador consultando | Vence a los 29 s medidos desde que cargó la página (200, 200, 401) |
| Restaurante inactivo en "Mi restaurante" | Vence a los 29 s (200, 200, 401) |
| Después de vencer | No consulta más; un solo mensaje "Tu sesión expiró" |
| Cliente navegando cada 18 s, ~80 s | No vence |
| Lista de pedidos del restaurante abierta, ~80 s | No vence |
| Pedido en curso del cliente abierto, ~80 s | No vence |

## No verificado
- "Todo o nada" ante un fallo a mitad de la transacción: solo revisado en el código (`Propagation.MANDATORY`).
- "Pedidos anteriores": la migración no inserta filas y había 0 avisos antes de las pruebas de `cliente1` y `restaurante1`.

## Desviaciones del plan
- `Layout.css`: se redujo el ancho base de la dirección y la búsqueda; con la campana, el carrito bajaba a otra línea a 1280 px.
- `Pedido.java`: se agregó `getUsuarioId()`.
- La pantalla de un pedido del restaurante se actualiza sola (mantiene la sesión) solo mientras el pedido no haya terminado.

## Datos que dejó la verificación
- Pedidos de prueba nuevos (números desde el 300) y sus avisos.
- El horario de `restaurante1` se amplió para probar y quedó de nuevo en 11:00–22:00.
- Los carritos de `cliente1` y `cliente2` estaban vacíos y quedaron vacíos.
