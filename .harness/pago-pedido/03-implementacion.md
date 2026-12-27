# Implementación: Pago y creación del pedido

## Historias
HU-01 a HU-04 implementadas.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

- **API** (backend en el 8081, PostgreSQL local, mapas simulados): 128 comprobaciones pasan.
- **Pantallas** (Chrome sin ventana, 1280 y 360 px): 24 comprobaciones pasan.
- **Log:** ni los números de tarjeta usados ni sus mensajes de validación aparecen. Ningún ERROR.

### Casos simultáneos
- **Último uso de un cupón, dos clientes a la vez:** 8 rondas. Siempre uno pagó con descuento y el otro recibió 409 "agotado", sin intento de cobro y con su carrito. Después pagó el total sin descuento.
- **Espera del cupón:** mientras un cliente esperaba 3 segundos a la pasarela sin respuesta, el segundo quedó detenido y luego obtuvo el cupón. El bloqueo actúa antes de cobrar.
- **Mismo pedido:** 2 pagos a la vez, y 5 rondas de 4. Siempre un solo cobro y la misma respuesta para todos.
- **Mismo pedido sin respuesta:** dos peticiones tardaron 3 y 6 segundos, una tras otra, y quedaron los dos intentos.

### No verificado
- El openrouteservice real.
- Las restricciones de la base por separado del servicio: no se intentó insertar datos inválidos directamente.

## Desviaciones del plan
- **V8:** el primer borrador de la V7 se aplicó sin aprobación, porque se puso en la carpeta de migraciones con el backend del 8080 activo. La V7 quedó como se aplicó y la V8 agrega las tres columnas. La regla para evitarlo está en CLAUDE.md.
- `CobroPedidoService` no existe: `CompraService` valida y coordina sin transacción, y `PedidoService` guarda y cobra con transacción.
- `UsoCuponRepository` no cambió: los usos se cuentan al leer el cupón después de bloquearlo.
- Archivos que no estaban en el plan: `DetallePedido.tsx` y `estadosPedido.ts`. `enFecha` pasó de `CuponesPage.tsx` a `formatos.ts`, para compartirla.

## Datos: qué quedó distinto
- **Pedidos:** 28 pagados de `cliente1` y 9 de `cliente2`, con sus intentos de pago. Ninguno sin pagar.
- **Cupones:** 14 de la verificación, desactivados, con 13 usos en total. Sus códigos empiezan por `UNO`, `ULT`, `ESP`, `OFF`, `ENV` y `UI`, seguidos de números.
- Lo demás se comparó antes y después, y quedó igual: carritos, direcciones, menú y horario de `restaurante1`, restaurantes, tarifas y cupones anteriores. Los productos y direcciones temporales se eliminaron. Avanzaron los números de id.

## Pendientes
- La consulta de pedidos del restaurante, cuando exista, debe excluir los que están en `CREADO`.
- La cancelación debe eliminar la fila de `usos_cupon` del pedido para devolver el cupón.
- `SESION_EXPIRACION` es de 2 horas por defecto y CLAUDE.md dice 30 minutos. Ya estaba así y no se cambió.
