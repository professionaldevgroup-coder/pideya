# Historias: Notificaciones dentro de la aplicación

## HU-01: Avisar al cliente cada cambio de estado
Como cliente, quiero recibir un aviso cada vez que mi pedido cambia de estado, para saber cómo va sin tener que revisarlo.

### Criterios de aceptación
Escenario: Un aviso por cambio
  Dado un pedido del cliente
  Cuando pasa a pagado, aceptado, en preparación, en camino, entregado o cancelado
  Entonces el cliente tiene un aviso nuevo y sin leer con el número del pedido, el restaurante, el estado nuevo y la fecha y hora de Bogotá

Escenario: Motivo de la cancelación
  Dado un pedido cancelado por el cliente, rechazado por el restaurante o vencido por tiempo sin respuesta
  Cuando el cliente mira el aviso
  Entonces distingue quién o qué lo canceló, con el motivo si lo hay

Escenario: Cambio rechazado
  Dado un intento de cambio de estado que no está permitido, o un pago rechazado
  Cuando se rechaza
  Entonces no se crea ningún aviso

Escenario: Acción repetida
  Dado un pedido que ya está en un estado
  Cuando se repite la acción que lo llevó allí
  Entonces no hay un segundo aviso de ese estado

Escenario: Todo o nada
  Dado un cambio de estado que falla antes de guardarse
  Cuando se deshace
  Entonces no queda ningún aviso de ese cambio, ni para el cliente ni para el restaurante

Escenario: Pedidos anteriores
  Dado los pedidos y cambios de estado que ya existían antes de esta funcionalidad
  Cuando se instala
  Entonces no se crean avisos por ellos; solo por los cambios posteriores

Escenario: Pedido sin pagar
  Dado un pedido recién creado
  Cuando todavía no se ha pagado
  Entonces no hay ningún aviso de él

### Fuera de alcance
- Correo, SMS y notificaciones push del navegador o del celular.

## HU-02: Avisar al restaurante los pedidos nuevos y las cancelaciones
Como restaurante, quiero recibir un aviso cuando entra un pedido o se cancela sin que yo lo haga, para atenderlo a tiempo y no preparar lo que ya no va.

### Criterios de aceptación
Escenario: Pedido pagado
  Dado un restaurante
  Cuando un cliente paga un pedido suyo
  Entonces el restaurante tiene un aviso nuevo y sin leer con el número del pedido, el nombre del restaurante, que es un pedido nuevo, el total y la fecha y hora de Bogotá

Escenario: Pedido sin pagar o pago rechazado
  Dado un pedido creado sin pagar, o con el pago rechazado
  Cuando el restaurante mira sus avisos
  Entonces no hay ninguno de ese pedido

Escenario: El cliente cancela un pedido pagado
  Dado un pedido pagado o aceptado
  Cuando el cliente lo cancela
  Entonces el restaurante tiene un aviso de que el cliente lo canceló

Escenario: Vencido por tiempo
  Dado un pedido pagado sin respuesta
  Cuando se cancela solo por tiempo
  Entonces el restaurante tiene un aviso de que venció, y el cliente el suyo

Escenario: Acciones propias
  Dado un pedido del restaurante
  Cuando el restaurante lo acepta, lo rechaza, lo prepara o lo despacha
  Entonces no recibe aviso

Escenario: Sin aviso
  Dado un pedido sin pagar que el cliente cancela, o un pedido que se entrega
  Cuando cambia de estado
  Entonces el restaurante no recibe aviso

Escenario: Privacidad entre restaurantes
  Dado dos restaurantes
  Cuando entra un pedido a uno
  Entonces el otro no recibe aviso

## HU-03: Contador de no leídas en el menú superior
Como cliente o restaurante, quiero ver en el menú cuántos avisos no he leído, para enterarme desde cualquier pantalla.

### Criterios de aceptación
Escenario: Contador visible
  Dado un cliente o restaurante con avisos sin leer
  Cuando está en cualquier pantalla, en escritorio o en celular (desde 360 px)
  Entonces ve en el menú superior el acceso a notificaciones con la cantidad de no leídas, sin abrir el menú recogido

Escenario: Sin no leídas
  Dado que no tiene avisos sin leer
  Cuando mira el menú superior
  Entonces ve el acceso a notificaciones sin número

Escenario: Muchas no leídas
  Dado más de 99 avisos sin leer
  Cuando mira el menú
  Entonces el contador muestra "99+"

Escenario: Se actualiza solo
  Dado una pantalla abierta
  Cuando llega un aviso nuevo
  Entonces el contador se consulta cada 10 segundos y sube sin recargar

Escenario: Sesión vencida
  Dado una pantalla abierta cuya sesión ya venció
  Cuando el contador consulta
  Entonces deja de consultar y no muestra errores repetidos

Escenario: El contador no alarga la sesión
  Dado una pantalla que no se actualiza sola y el usuario sin actividad
  Cuando pasa el tiempo de expiración de sesión
  Entonces la sesión expira igual, aunque el contador se haya estado consultando

Escenario: Administrador y visitante
  Dado el administrador, o alguien sin sesión
  Cuando mira el menú superior
  Entonces no ve el acceso a notificaciones, y consultar avisos por fuera de la pantalla se rechaza

## HU-04: Ver y leer las notificaciones
Como cliente o restaurante, quiero ver mis avisos y marcarlos como leídos, para saber cuáles ya revisé.

### Criterios de aceptación
Escenario: Lista
  Dado un usuario con avisos
  Cuando abre notificaciones desde el menú
  Entonces ve primero el más reciente y distingue los no leídos de los leídos
  Y cada aviso dice el número del pedido, el restaurante y qué pasó

Escenario: De 10 en 10
  Dado un usuario con 23 avisos
  Cuando recorre las páginas
  Entonces ve 10, 10 y 3

Escenario: Abrir un aviso
  Dado un aviso sin leer
  Cuando lo elige
  Entonces queda leído, el contador baja en uno
  Y llega a ese pedido: el cliente a su detalle, y el restaurante a ese pedido en su pantalla de pedidos, también si está cancelado

Escenario: Marcar todas
  Dado varios avisos sin leer, incluso en otras páginas
  Cuando elige "Marcar todas como leídas"
  Entonces quedan todos leídos y el contador desaparece

Escenario: Se conserva
  Dado avisos leídos y sin leer
  Cuando cierra sesión y vuelve a entrar
  Entonces siguen en el mismo estado

Escenario: Llega uno nuevo con la lista abierta
  Dado la primera página abierta
  Cuando llega un aviso
  Entonces aparece en la lista en 10 segundos o menos

Escenario: Sin avisos
  Dado un usuario sin avisos
  Cuando abre notificaciones
  Entonces ve un mensaje de que no tiene notificaciones

Escenario: Error al consultar
  Dado que la lista no se puede consultar
  Cuando abre notificaciones
  Entonces ve un mensaje claro y puede reintentar

Escenario: Aviso ajeno
  Dado un aviso de otro usuario, del mismo rol o de otro
  Cuando alguien intenta marcarlo como leído
  Entonces se responde 404, igual que si no existiera, y sigue sin leer

### Fuera de alcance
- Borrar avisos, preferencias y sonido.

## Supuestos
- El cliente recibe aviso de todos los cambios, también de los que causa él mismo (pagar y cancelar).
- El pedido es "nuevo" para el restaurante cuando queda pagado, no cuando se crea.
- El restaurante recibe aviso de las cancelaciones que no hace: del cliente (pedido ya pagado) y por tiempo vencido.
- El administrador no tiene notificaciones.
- Los pedidos anteriores a esta funcionalidad no generan avisos.
- Un aviso se lee al elegirlo o con "Marcar todas"; abrir la lista no lo marca.
- No se escriben pruebas automatizadas (CLAUDE.md): cada criterio se verifica con la aplicación corriendo.
