# Historias: Pago y creación del pedido

## HU-01: Pagar y crear el pedido
Como cliente, quiero pagar desde el resumen, para que el restaurante reciba mi pedido.

### Criterios de aceptación
Escenario: Pago aprobado
  Dado un resumen con cobertura y sin impedimentos
  Cuando paga con una tarjeta que la pasarela aprueba
  Entonces el pedido queda pagado, ve el comprobante y su carrito queda vacío

Escenario: Lo pagado no cambia después
  Dado un pedido pagado
  Cuando el restaurante cambia un precio o elimina un producto, el administrador cambia las tarifas o el cliente cambia o elimina la dirección
  Entonces el pedido conserva la copia de lo comprado: productos, precios, notas, restaurante, dirección con su punto, distancia, envío, descuento y total

Escenario: Datos de la tarjeta inválidos
  Dado el formulario de pago
  Cuando envía un número que no tiene 16 dígitos, un titular vacío, un vencimiento mal escrito o ya pasado, o un código que no tiene 3 dígitos
  Entonces ve el motivo junto al campo, no se cobra y el pedido sigue sin pagar

Escenario: Límite del vencimiento
  Dado una tarjeta que vence en el mes actual, en hora de Bogotá
  Cuando paga
  Entonces se acepta, y se rechaza por vencida si el mes ya pasó

Escenario: Algo impide pedir
  Dado que, después de abrir el resumen, el restaurante se suspendió o cerró, un producto se agotó, se eliminó o cambió de precio sin que el cliente lo aceptara, o el subtotal quedó por debajo del mínimo
  Cuando paga
  Entonces no se cobra, ve cuál fue el problema y conserva el carrito

Escenario: El total cambió
  Dado un total que el cliente ya vio
  Cuando paga ese total y el calculado ahora es distinto, por un precio, una tarifa, el cupón o la dirección
  Entonces no se cobra y ve el resumen nuevo, para confirmarlo antes de pagar

Escenario: Sin cobertura o sin verificar
  Dado una dirección sin cobertura, o cuya cobertura no se pudo verificar
  Cuando intenta pagar
  Entonces no se cobra y ve cuál de los dos es el motivo

Escenario: Carrito vacío
  Dado un cliente con el carrito vacío
  Cuando intenta pagar
  Entonces no se cobra y ve que no hay productos

Escenario: Doble clic o petición repetida
  Dado un pedido listo para pagar
  Cuando envía el pago dos veces, al mismo tiempo o una después de la otra
  Entonces hay un solo pedido y un solo cobro, y ambas respuestas muestran el mismo comprobante

Escenario: Datos de la tarjeta protegidos
  Dado un pago aprobado, rechazado o con datos inválidos
  Cuando se revisan las respuestas y los logs
  Entonces no aparecen el número completo ni el código de seguridad: solo los últimos 4 dígitos

Escenario: El restaurante no ve pedidos sin pagar
  Dado un pedido sin pagar
  Cuando el restaurante usa la aplicación
  Entonces no lo ve de ninguna forma

Escenario: Pagar el pedido de otro
  Dado un pedido sin pagar de otro cliente
  Cuando intenta pagarlo
  Entonces se responde 404, igual que si no existiera, y no se cobra

Escenario: Dirección ajena o sin permiso
  Dado un cliente que usa la dirección de otro, o un usuario que no es cliente
  Cuando intenta pagar
  Entonces en el primer caso se responde como si la dirección no existiera, y en el segundo se rechaza

### Fuera de alcance
- Otros medios de pago y guardar tarjetas.
- Que el restaurante vea o acepte el pedido, y el límite de 5 minutos para responder.

## HU-02: Reintentar un pago rechazado
Como cliente, quiero intentar de nuevo cuando rechazan mi pago, para no armar el carrito otra vez.

### Criterios de aceptación
Escenario: Pago rechazado
  Dado un resumen listo para pagar
  Cuando la pasarela rechaza la tarjeta
  Entonces ve el motivo del rechazo, puede intentar de nuevo y conserva el carrito, la dirección y el cupón

Escenario: La pasarela no responde
  Dado un resumen listo para pagar
  Cuando la pasarela no responde
  Entonces no hay cobro, el pedido sigue sin pagar, conserva el carrito y puede reintentar
  Y el mensaje es distinto al de un rechazo

Escenario: Registro de intentos
  Dado un pedido con un pago rechazado, uno sin respuesta y uno aprobado
  Cuando consulta el pedido
  Entonces están los tres intentos en orden, cada uno con su resultado y su hora

Escenario: Reintento aprobado
  Dado un pago rechazado
  Cuando paga con una tarjeta que la pasarela aprueba
  Entonces queda un solo pedido, pagado y cobrado una vez

Escenario: Cambiar el carrito antes de reintentar
  Dado un pago rechazado
  Cuando cambia productos, dirección o cupón, y paga
  Entonces el pedido y el cobro corresponden a lo que muestra el resumen actual

Escenario: Volver después
  Dado un pago rechazado
  Cuando cierra el navegador y vuelve a entrar
  Entonces conserva el carrito y puede pagar

### Fuera de alcance
- Límite de intentos.

## HU-03: Ver el comprobante y los cambios de estado
Como cliente, quiero ver el comprobante de mi pedido, para saber qué pagué y cuándo.

### Criterios de aceptación
Escenario: Comprobante
  Dado un pedido pagado
  Cuando abre su comprobante
  Entonces ve el número de pedido, restaurante, dirección, productos con cantidad, precio y nota, subtotal, envío, descuento con su cupón, total, fecha y hora del pago, últimos 4 dígitos de la tarjeta y número de aprobación

Escenario: Cambios de estado
  Dado un pedido pagado
  Cuando abre su comprobante
  Entonces ve los estados Creado y Pagado en orden, cada uno con su fecha y hora de Bogotá

Escenario: Volver al comprobante
  Dado un comprobante abierto
  Cuando recarga la página
  Entonces ve los mismos datos

Escenario: Pedido ajeno o inexistente
  Dado un pedido de otro cliente o uno que no existe
  Cuando intenta abrir su comprobante
  Entonces ve que no existe, sin distinguir los casos

Escenario: Pedido propio sin pagar
  Dado un pedido propio sin pago aprobado
  Cuando abre su comprobante
  Entonces ve que aún no está pagado y un enlace para pagarlo

Escenario: Sin permiso
  Dado un restaurante, un administrador o un visitante
  Cuando intenta abrir un comprobante de cliente
  Entonces se rechaza

### Fuera de alcance
- Historial de pedidos, envío por correo y descarga en PDF.

## HU-04: Registrar el uso del cupón
Como administrador, quiero que cada cupón se gaste solo al pagar y nunca más veces de su límite, para controlar la promoción.

### Criterios de aceptación
Escenario: Se gasta al pagar
  Dado un pedido con un cupón que descuenta
  Cuando el pago se aprueba
  Entonces los usos del cupón suben en uno y ese cliente no lo puede volver a usar

Escenario: Pago rechazado
  Dado un pedido con cupón
  Cuando la pasarela rechaza el pago
  Entonces los usos no cambian y el cliente puede reintentar con el mismo cupón

Escenario: Último uso al mismo tiempo
  Dado un cupón con un solo uso disponible, aplicado por dos clientes
  Cuando los dos pagan al mismo tiempo con tarjetas que se aprueban
  Entonces uno paga con el descuento
  Y al otro no se le cobra, ve que el cupón está agotado, conserva su carrito y puede pagar el nuevo total sin descuento

Escenario: El cupón deja de ser válido antes de pagar
  Dado un resumen con descuento
  Cuando el cupón vence, se agota o se desactiva y el cliente paga
  Entonces no se cobra, ve el motivo y el resumen muestra el total sin descuento

Escenario: Cupón que no descuenta
  Dado un resumen que ya muestra un cupón rechazado y un total sin descuento
  Cuando paga
  Entonces el pago sigue su curso sin descuento y no se registra uso del cupón

### Fuera de alcance
- Devolver el uso al cancelar: se hará con la cancelación.

## Supuestos
- **Decide la tarjeta.** La pasarela aprueba cualquier tarjeta con datos válidos, salvo tres números de prueba: `4000 0000 0000 0002` (rechazada por el banco), `4000 0000 0000 9995` (fondos insuficientes) y `4000 0000 0000 0408` (la pasarela no responde). La pantalla los muestra, porque el pago es simulado.
- **Un solo pedido sin pagar por cliente.** El pedido se crea al continuar desde el resumen hacia el pago. Mientras no se pague queda en Creado, y al volver a continuar desde el resumen se usa ese mismo pedido, actualizado con el carrito de ese momento.
- El carrito se vacía solo cuando el pago se aprueba.
- No se guardan el número completo, el titular, el vencimiento ni el código de la tarjeta: solo los últimos 4 dígitos.
- Un intento de pago es una solicitud que llegó a la pasarela. Los pagos detenidos antes, por datos inválidos o porque algo cambió, no cuentan como intento.
- El límite de usos se protege antes de cobrar: nunca se cobra a quien no obtuvo el cupón.
- Solo ocurren las transiciones a Creado y a Pagado. Cancelación, reembolso y los demás estados quedan para otra funcionalidad, con la misma forma de registro.
- Hasta que exista el historial, al comprobante se llega después de pagar o con su dirección web.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
