# Historias: Gestión del pedido

## HU-01: Ver los pedidos recibidos
Como restaurante, quiero ver los pedidos pagados de mi restaurante, para saber qué tengo que atender.

### Criterios de aceptación
Escenario: Pedidos por atender
  Dado un restaurante con pedidos pagados, aceptados, en preparación y en camino
  Cuando abre sus pedidos
  Entonces ve cada uno con su número, estado, hora del pago, productos con cantidad y nota, y total
  Y están en orden, del que se pagó primero al más reciente

Escenario: Tiempo para responder
  Dado un pedido pagado sin respuesta
  Cuando el restaurante lo ve
  Entonces ve cuánto tiempo le queda, y que se agotó cuando llega a cero

Escenario: Nunca los pedidos sin pagar
  Dado un pedido sin pagar, con o sin intentos de pago rechazados, y otro que el cliente canceló antes de pagar
  Cuando el restaurante abre sus pedidos o consulta uno de ellos por su número
  Entonces no aparecen en la lista, y al consultarlos se responde que no existen

Escenario: Pedidos terminados
  Dado pedidos pagados que después se cancelaron, o que ya se entregaron
  Cuando abre sus pedidos
  Entonces los ve aparte de los que tiene por atender, del más reciente al más antiguo, y los cancelados indican la causa

Escenario: Pedido nuevo
  Dado un restaurante con sus pedidos abiertos en pantalla
  Cuando un cliente paga un pedido o cancela uno pagado
  Entonces la lista se actualiza sola cada 10 segundos y muestra el cambio, sin recargar la página

Escenario: Sin pedidos
  Dado un restaurante que no ha recibido pedidos pagados
  Cuando abre sus pedidos
  Entonces ve que aún no tiene

Escenario: Pedidos de otro restaurante
  Dado un pedido pagado de otro restaurante
  Cuando intenta verlo o cambiarlo
  Entonces se responde 404, igual que si no existiera, y el pedido no cambia

Escenario: Sin permiso
  Dado un cliente, un administrador o un visitante
  Cuando intenta ver o cambiar los pedidos de un restaurante
  Entonces se rechaza

### Fuera de alcance
- Filtros, búsqueda, reportes y avisos con sonido o por correo.

## HU-02: Aceptar, preparar y despachar
Como restaurante, quiero avanzar el pedido por cada paso, para que el cliente sepa cómo va.

### Criterios de aceptación
Escenario: Avance completo
  Dado un pedido pagado dentro del tiempo para responder
  Cuando el restaurante lo acepta, empieza a prepararlo y lo despacha
  Entonces pasa por Aceptado, En preparación y En camino, cada uno con su fecha y hora

Escenario: Solo la acción que sigue
  Dado un pedido en cualquier estado
  Cuando el restaurante lo ve
  Entonces solo se le ofrecen las acciones permitidas en ese estado

Escenario: Transición no permitida
  Dado un pedido en cualquier estado
  Cuando intenta un paso que no sigue, como despachar uno aceptado, aceptar uno cancelado o repetir uno ya hecho
  Entonces se rechaza con el motivo y el pedido no cambia

Escenario: El pedido cambió mientras tanto
  Dado un pedido que el cliente canceló después de que el restaurante abrió la pantalla
  Cuando el restaurante intenta aceptarlo o prepararlo
  Entonces ve el motivo y el estado actual del pedido

Escenario: El cliente ve el avance
  Dado un cliente con su pedido abierto en pantalla
  Cuando el restaurante cambia el estado
  Entonces la página se actualiza sola cada 10 segundos y muestra el estado nuevo con su hora de Bogotá, sin recargarla

Escenario: Restaurante cerrado o suspendido
  Dado un pedido ya pagado
  Cuando el restaurante cierra o el administrador lo suspende
  Entonces todavía puede ver, aceptar, rechazar, preparar y despachar ese pedido

### Fuera de alcance
- La ruta, la moto simulada y el paso a Entregado: un pedido despachado se queda en En camino hasta que exista el seguimiento.

## HU-03: Rechazar un pedido
Como restaurante, quiero rechazar un pedido que no puedo atender, para que el cliente recupere su dinero.

### Criterios de aceptación
Escenario: Rechazo
  Dado un pedido pagado sin respuesta y dentro del tiempo para responder
  Cuando el restaurante escribe el motivo y lo rechaza
  Entonces queda cancelado y se reembolsa el total pagado una sola vez

Escenario: Motivo obligatorio
  Dado un pedido pagado sin respuesta
  Cuando lo rechaza sin motivo, solo con espacios o con más de 200 caracteres
  Entonces ve el error junto al campo y el pedido no cambia

Escenario: El cliente ve el rechazo
  Dado un pedido rechazado
  Cuando el cliente lo abre
  Entonces ve que lo canceló el restaurante, el motivo que escribió, la hora, y el valor y la hora del reembolso, junto con el pago original

Escenario: Devolución del cupón
  Dado un pedido rechazado que se pagó con un cupón
  Cuando el cliente aplica el cupón en otro pedido
  Entonces lo puede usar si sigue vigente, y los usos del cupón bajaron en uno

Escenario: Cupón que ya no está vigente
  Dado un pedido pagado con un cupón que después venció o se desactivó
  Cuando el restaurante lo rechaza
  Entonces los usos bajan en uno, pero el cliente no lo puede aplicar y ve el motivo

Escenario: Rechazo fuera de tiempo o de estado
  Dado un pedido aceptado, en preparación, en camino o cancelado
  Cuando el restaurante intenta rechazarlo
  Entonces se impide con el motivo, y no hay otro reembolso

### Fuera de alcance
- Cancelar un pedido que el restaurante ya aceptó.

## HU-04: Rechazo automático por tiempo
Como cliente, quiero que mi pedido se cancele si el restaurante no responde, para no esperar indefinidamente.

### Criterios de aceptación
Escenario: El restaurante no responde
  Dado un pedido pagado
  Cuando pasan 5 minutos desde el pago sin que lo acepte ni lo rechace
  Entonces queda cancelado, se reembolsa una sola vez y se devuelve el cupón
  Y el cliente ve que lo canceló el sistema porque el restaurante no respondió a tiempo
  Y ocurre aunque nadie tenga la aplicación abierta

Escenario: Límite exacto
  Dado un pedido pagado
  Cuando el restaurante lo acepta a los 4:59
  Entonces queda aceptado y ya no se cancela por tiempo
  Y si intenta aceptarlo o rechazarlo a los 5:00 o después, se impide por tiempo agotado, aunque el sistema todavía no lo haya cancelado

Escenario: Pedidos que no aplican
  Dado un pedido sin pagar, aceptado, en preparación, en camino o cancelado
  Cuando pasan más de 5 minutos
  Entonces no cambia

Escenario: La aplicación estuvo apagada
  Dado un pedido pagado cuyo tiempo se cumplió con la aplicación apagada
  Cuando la aplicación arranca
  Entonces se cancela y se reembolsa

Escenario: Un pedido con problemas no detiene a los demás
  Dado varios pedidos con el tiempo agotado
  Cuando la cancelación de uno falla
  Entonces los demás se cancelan, y ese se vuelve a intentar después

Escenario: Tiempo configurable
  Dado un tiempo de respuesta distinto en la configuración
  Cuando se paga un pedido
  Entonces se cancela según ese tiempo

### Fuera de alcance
- Cambiar el tiempo desde la pantalla del administrador.

## HU-05: Cancelar el pedido
Como cliente, quiero cancelar mi pedido antes de que lo preparen, para no pagar algo que ya no quiero.

### Criterios de aceptación
Escenario: Cancelar un pedido pagado
  Dado un pedido propio, pagado o aceptado
  Cuando el cliente lo cancela y lo confirma
  Entonces queda cancelado, ve que lo canceló él, se reembolsa el total una sola vez y se devuelve el cupón

Escenario: Cancelar un pedido sin pagar
  Dado un pedido propio sin pagar
  Cuando lo cancela y lo confirma
  Entonces queda cancelado sin reembolso, los usos del cupón no cambian, conserva el carrito y puede empezar otro pedido desde el resumen

Escenario: Pagar un pedido cancelado
  Dado un pedido cancelado
  Cuando intenta pagarlo
  Entonces no se cobra y ve que está cancelado

Escenario: Ya está en preparación
  Dado un pedido en preparación, en camino, entregado o cancelado
  Cuando el cliente lo ve
  Entonces no se le ofrece cancelar, y si lo intenta se rechaza con el motivo y no hay reembolso

Escenario: No confirma
  Dado un pedido que se puede cancelar
  Cuando elige cancelar y no confirma
  Entonces el pedido no cambia

Escenario: Dos acciones al mismo tiempo
  Dado un pedido pagado que ven el cliente y el restaurante
  Cuando coinciden dos de estas acciones: aceptar, rechazar, cancelar o el rechazo automático
  Entonces solo una se aplica, y a quien pidió la otra se le responde 409 con el estado actual del pedido
  Y si el pedido quedó aceptado, el cliente ve que ya lo aceptaron y puede cancelarlo de nuevo

Escenario: Un solo reembolso
  Dado un pedido pagado
  Cuando se cancela varias veces, al mismo tiempo o una después de la otra
  Entonces hay un solo reembolso, y la base de datos no admite un segundo

Escenario: Todo o nada
  Dado un pedido pagado con cupón
  Cuando falla el cambio de estado, el reembolso o la devolución del cupón
  Entonces no se aplica ninguno de los tres: el pedido sigue pagado y con el cupón usado

Escenario: Pedido ajeno o sin permiso
  Dado un pedido de otro cliente, o un usuario que no es cliente
  Cuando intenta cancelarlo
  Entonces en el primer caso se responde 404, igual que si no existiera, en el segundo se rechaza, y el pedido no cambia

### Fuera de alcance
- Cancelar o cambiar solo algunos productos.
- Historial de pedidos del cliente.

## Supuestos
- **El reembolso es por el total y siempre se aprueba.** La pasarela es simulada y devuelve el dinero a la misma tarjeta al momento. Si llegara a fallar, el pedido no se cancela y se puede volver a intentar: nunca queda cancelado sin reembolso.
- **El motivo es obligatorio solo cuando rechaza el restaurante.** El cliente no tiene que explicar por qué cancela.
- **El restaurante no ve datos personales del cliente:** ni nombre, ni teléfono, ni dirección, ni tarjeta. No los necesita, porque la entrega la hace la moto simulada.
- Cancelar no vuelve a llenar el carrito con los productos de un pedido pagado.
- El cliente cancela desde la página de su pedido. Como aún no hay historial, llega a ella después de pagar o con su dirección web.
- Los 5 minutos son exactos para aceptar o rechazar. La cancelación automática puede verse unos segundos después.
- **Pedidos existentes:** los 37 pedidos pagados de verificaciones anteriores ya superaron los 5 minutos. Se cancelarán y reembolsarán, y devolverán sus cupones, la primera vez que arranque el backend con esta funcionalidad.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
