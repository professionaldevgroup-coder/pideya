# Implementación: Entrega y seguimiento

## Historias
HU-01 a HU-06 implementadas, con los 8 casos y las 7 precisiones de la aprobación.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan. Las comprobaciones se hicieron con el backend en el 8081, PostgreSQL local y mapas simulados, salvo donde se indica.

| Qué | Comprobaciones |
|---|---|
| API: posición, tiempo, permisos, entrega y fallas de la ruta | 41 |
| 20 seguimientos simultáneos, en dos corridas, y 60 conexiones | 15 |
| Reinicio, cambio de velocidad, aplicación apagada y valores inválidos | 18 |
| Despacho sin bloquear el pedido, y dos despachos a la vez | 3 |
| Límites exactos y falla de una entrega, con reloj fijo y un programa temporal | 23 |
| openrouteservice real: 71 puntos, y el despacho completo tardó 996 ms | 2 |
| Pantallas en Chrome sin ventana, a 1280 y 360 px | 36 |

Todas pasan en la última corrida.

### 20 seguimientos simultáneos
20 pedidos distintos en camino, cada uno con su conexión abierta. "Pago" es la compra completa: carrito, resumen, pedido, pago, aceptación y cancelación.

| Conexiones a la base | Catálogo sin / con seguimientos (mediana) | Pago sin / con seguimientos (mediana) | 30 catálogos a la vez |
|---|---|---|---|
| 10, las normales | 2 ms / 12 ms | 29 ms / 69 ms | 52 ms |
| Solo 2 | 2 ms / 3 ms | 30 ms / 31 ms | 22 ms |

- Con solo 2 conexiones a la base y 20 seguimientos abiertos, todo siguió respondiendo: un seguimiento no retiene ninguna.
- Los envíos llegaron cada 2,00 a 2,02 segundos, y los 20 pedidos quedaron entregados una sola vez.
- Hay 3 hilos programados, los mismos con y sin seguimientos. Con 60 conexiones abiertas, los 13 hilos de Tomcat seguían libres.
- La ruta se leyó de la base una vez por seguimiento.

### Errores encontrados y corregidos
- La ruta no se podía guardar con el tipo JSON simple, y el despacho respondía 500. Se corrigió en `Recorrido.java`.
- En modo de desarrollo, al recargar, la moto no miraba hacia donde avanza hasta el segundo envío.

### No verificado
- Las imágenes reales de OpenStreetMap: se usaron imágenes simuladas, para no cargar su servicio.
- Un lector de pantalla real. Se comprobó que solo cambia el texto anunciado al cambiar el estado.
- El fallo de una entrega se simuló sin base de datos.

## Desviaciones del plan
- `RUTA_ESPERA=3s` es nueva, por la precisión 4. Las demás consultas de mapas conservan sus 5 segundos.
- `SimuladorEntregaService` también recibe la distancia guardada en el pedido, porque la duración depende de ella.
- La API envía además el tramo de la ruta por el que va la moto, para que el deslizamiento siga las vías en lugar de cortar esquinas.
- Archivos que no estaban en el plan: `ConexionesSeguimiento.java`, `PosicionMoto.java`, `PedidoEnCaminoDto.java` y `MotoEnRuta.tsx`.

## Datos: qué quedó distinto
- **V10 aplicada.** Los 5 pedidos que ya estaban en camino (39, 44, 46, 220 y 225) quedaron entregados.
- **Pedidos de la verificación:** todos de `cliente1` en `restaurante1`. Quedaron 63 entregados, y los demás cancelados y reembolsados.
- Los 7 pedidos que estaban en preparación siguen igual.
- Carritos, direcciones, menú y horario de `restaurante1` se compararon y quedaron igual. Las direcciones temporales se eliminaron.

## Pendientes
- El mapa puede tardar hasta 10 segundos en aparecer después del despacho, porque depende de la consulta periódica del pedido.
- La aplicación web usa una conexión por pestaña: con 6 seguimientos en el mismo navegador, las demás peticiones esperan.
