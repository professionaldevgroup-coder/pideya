# Implementación: Gestión del pedido

## Historias
HU-01 a HU-05 implementadas, con los 10 casos y las 4 precisiones de la aprobación.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

- **API** (backend en el 8081, PostgreSQL local, mapas simulados): 617 comprobaciones pasan, incluidos los casos simultáneos.
- **Pantallas** (Chrome sin ventana, 1280 y 360 px): 38 comprobaciones pasan. La primera corrida tuvo 3 fallos del guion, que actuó sobre pedidos pendientes de otra comprobación. Se repitió con la lista limpia.
- **Coherencia final:** los 227 pedidos de los dos clientes tienen reembolso solo si se pagaron y se cancelaron.
- **Log:** no aparecen números de tarjeta, notas ni direcciones.

### Casos simultáneos
En todos, una petición recibió 200 y la otra 409 con el `estadoActual` correcto, y hubo reembolso solo si el pedido quedó cancelado.

| Caso | Rondas | Resultado |
|---|---|---|
| Aceptar y cancelar | 20 | 9 aceptados, 11 cancelados. Los aceptados se pudieron cancelar después |
| Aceptar y rechazo automático | 40, con la aceptación entre 30 ms antes y 15 ms después del límite | 9 aceptados, 31 cancelados por el sistema. Ninguno aceptado fuera de plazo |
| Dos cancelaciones | 20, y 5 con seis a la vez | Un reembolso y un cupón devuelto en cada una |
| Rechazar y cancelar | 15 | Siempre ganó el cliente |
| Aceptar y rechazar | 10 | 8 aceptados, 2 rechazados |
| Preparar y cancelar | 15 | 7 en preparación, 8 cancelados |
| Pagar y cancelar | 35 | 18 pagados, 17 cancelados sin cobro |

En la tabla, "aceptar y rechazo automático" usó un plazo de 2 segundos y la tarea cada 20 ms, para forzar la coincidencia.

### Plazo, con 5 minutos y la tarea detenida
- Aceptar a los 4:59: 200. Aceptar o rechazar a los 5:00: 409 con `estadoActual` `PAGADO`.
- Al arrancar de nuevo, los pedidos vencidos se cancelaron. Los aceptados y el que estaba sin pagar no cambiaron.

### Todo o nada
En una copia temporal fuera del repositorio:
- Con una pasarela que falla al reembolsar, el pedido siguió pagado, sin cancelación y con el cupón usado, tanto si cancelaba el cliente como si rechazaba el restaurante.
- Con un segundo reembolso del mismo pedido, la restricción `reembolsos_pedido_id_key` lo impidió y se deshizo todo.
- La tarea canceló los demás pedidos y siguió reintentando esos dos.

### No verificado
- Las restricciones de la V9 sobre responsable y motivo, por separado del servicio: no se intentó insertar datos inválidos directamente.
- Un fallo al devolver el cupón. Se probó el del reembolso, que es el último paso de la misma transacción.
- La pestaña oculta se simuló en el navegador, sin cambiar de pestaña de verdad.
- El openrouteservice real.

## Desviaciones del plan
- El botón de cancelar también está en la página de pago, porque sin él un pedido sin pagar solo se podía cancelar escribiendo su dirección web.
- Archivos que no estaban en el plan: `CancelarPedido.tsx` y `AvisoActualizacion.tsx`.
- Además del plan, por las precisiones: expiración de 2 horas y su excepción en CLAUDE.md, README.md y .env.example.

## Datos: qué quedó distinto
- **V9 aplicada.** Los 37 pedidos pagados que ya existían quedaron cancelados y reembolsados, y sus 13 usos de cupón se devolvieron.
- **Pedidos de la verificación:** `cliente1` tiene 5 en camino y 7 en preparación. Aparecen en "Por atender" de `restaurante1`. Los demás quedaron cancelados.
- **Cupones:** 7 nuevos, desactivados, con códigos que empiezan por `GP`.
- Carritos, direcciones, menús, horarios, estado de los restaurantes y cupones anteriores se compararon y quedaron igual.

## Pendientes
- Un pedido despachado se queda en En camino hasta que exista el seguimiento. Como la lista va del más antiguo al más reciente, esos pedidos quedan antes que los nuevos por aceptar.
- El reembolso se pide dentro de la transacción: con una pasarela real habría que separar la solicitud del registro.
