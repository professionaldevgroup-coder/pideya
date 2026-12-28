# Historias: Historial de pedidos

## HU-01: Ver "Mis pedidos"
Como cliente, quiero ver la lista de mis pedidos, para saber cómo van los que están en curso y revisar los anteriores.

### Criterios de aceptación
Escenario: Acceso desde el menú
  Dado un cliente con sesión iniciada
  Cuando abre el menú, en escritorio o en celular
  Entonces ve la opción "Mis pedidos" y al elegirla llega a su lista de pedidos
  Y el restaurante y el administrador no ven esa opción

Escenario: En curso primero
  Dado un cliente con pedidos en curso y pedidos anteriores
  Cuando abre "Mis pedidos"
  Entonces ve primero el grupo "En curso" (sin pagar, pagado, aceptado, en preparación y en camino) y después "Anteriores" (entregados y cancelados)
  Y en cada grupo el más reciente aparece primero, aunque un pedido anterior sea más nuevo que uno en curso

Escenario: De 10 en 10
  Dado un cliente con 23 pedidos
  Cuando recorre las páginas de "Mis pedidos"
  Entonces ve 10, 10 y 3, con el orden anterior aplicado a toda la lista y no a cada página, sin repetir ni omitir pedidos

Escenario: Límite de página
  Dado un cliente con 10 pedidos o menos
  Cuando abre "Mis pedidos"
  Entonces no ve controles de página

Escenario: Página que no existe
  Dado un número de página negativo, no numérico o mayor que la última
  Cuando el cliente abre la lista con él
  Entonces se muestra la primera página si no es válido, o una página vacía con enlace a la primera si es mayor que la última

Escenario: Acciones de la lista
  Dado los pedidos en la lista
  Cuando el cliente los mira
  Entonces el pedido sin pagar tiene "Continuar al pago", que lleva a pagarlo
  Y el pedido en camino tiene "Ver seguimiento", que lleva al mapa
  Y los demás no tienen ninguna de las dos

Escenario: Datos de cada pedido
  Dado un pedido en la lista
  Cuando el cliente lo mira
  Entonces ve su número, el restaurante, la fecha y hora de Bogotá, el total y el estado con su ícono

Escenario: Estado actualizado
  Dado la lista abierta con un pedido en curso
  Cuando su estado cambia
  Entonces la lista lo muestra en 10 segundos o menos, sin recargar, y lo pasa a "Anteriores" si quedó entregado o cancelado

Escenario: Sin pedidos
  Dado un cliente que nunca ha pedido
  Cuando abre "Mis pedidos"
  Entonces ve un mensaje de que no tiene pedidos y un enlace a los restaurantes

Escenario: Solo hay pedidos de un grupo
  Dado un cliente sin pedidos en curso, o sin pedidos anteriores
  Cuando abre "Mis pedidos"
  Entonces solo ve el grupo que tiene pedidos

Escenario: Error al consultar
  Dado que la lista no se puede consultar
  Cuando el cliente abre "Mis pedidos"
  Entonces ve un mensaje claro y puede reintentar

Escenario: Privacidad
  Dado dos clientes con pedidos
  Cuando cada uno abre "Mis pedidos"
  Entonces solo ve los suyos
  Y sin sesión, o con otro rol, la consulta se rechaza

### Fuera de alcance
- Filtros y búsqueda.
- Historial del restaurante y del administrador.

## HU-02: Ver el detalle de un pedido
Como cliente, quiero abrir un pedido de la lista, para revisar qué pedí, cuánto pagué y qué pasó con él.

### Criterios de aceptación
Escenario: Abrir el detalle
  Dado un pedido en la lista
  Cuando el cliente lo elige
  Entonces ve el detalle que ya existe: productos, notas, dirección, costos, total, comprobante, estados con fecha y hora, cancelación y reembolso si los hay, y el seguimiento si está en camino

Escenario: Datos de ese momento
  Dado un pedido anterior cuyos productos cambiaron de precio o ya no existen
  Cuando el cliente abre su detalle
  Entonces ve los nombres y precios que pagó o vio en ese momento

Escenario: Pedido cancelado
  Dado un pedido cancelado
  Cuando el cliente abre su detalle
  Entonces ve quién lo canceló, el motivo si lo hay y, si estaba pagado, el valor, la fecha y la aprobación del reembolso

Escenario: Volver a la lista
  Dado el detalle de un pedido
  Cuando el cliente quiere volver
  Entonces tiene un enlace a "Mis pedidos"

Escenario: Pedido ajeno
  Dado el número de un pedido de otro cliente
  Cuando intenta abrirlo
  Entonces se responde 404, igual que si no existiera

## HU-03: Repetir un pedido
Como cliente, quiero repetir un pedido anterior, para volver a pedir lo mismo sin armar el carrito producto por producto.

### Criterios de aceptación
Escenario: Todo disponible
  Dado un pedido entregado o cancelado y el carrito vacío
  Cuando el cliente elige "Repetir pedido" en su detalle
  Entonces llega al carrito con los mismos productos, cantidades y notas, a los precios actuales
  Y no se crea ningún pedido ni se hace ningún cobro

Escenario: Precio distinto
  Dado un producto del pedido que ahora cuesta más o menos
  Cuando el cliente repite el pedido
  Entonces el carrito tiene el precio actual y se le avisa qué producto cambió, con el precio anterior y el nuevo

Escenario: Algunos productos no disponibles
  Dado un pedido con un producto agotado o eliminado y otro disponible
  Cuando el cliente lo repite
  Entonces se agregan solo los disponibles y se le avisa cuáles no se agregaron

Escenario: Ningún producto disponible
  Dado un pedido cuyos productos están todos agotados o eliminados
  Cuando el cliente lo repite
  Entonces se le explica que no hay nada para agregar y su carrito no cambia

Escenario: Restaurante suspendido
  Dado un pedido de un restaurante suspendido o inactivo
  Cuando el cliente lo repite
  Entonces se rechaza con ese motivo y su carrito no cambia

Escenario: Sin cobertura
  Dado que el restaurante no entrega en la dirección elegida junto a "Repetir pedido"
  Cuando el cliente repite el pedido
  Entonces se rechaza con ese motivo y su carrito no cambia

Escenario: Cobertura sin verificar
  Dado que el servicio de mapas no responde
  Cuando el cliente repite el pedido
  Entonces los productos quedan en el carrito, igual que al agregar uno, y la cobertura se vuelve a validar antes de pagar

Escenario: Sin direcciones
  Dado un cliente sin direcciones registradas
  Cuando intenta repetir un pedido
  Entonces se le pide registrar una primero

Escenario: Restaurante cerrado
  Dado un restaurante activo pero fuera de horario
  Cuando el cliente repite el pedido
  Entonces los productos quedan en el carrito, que indica que está cerrado y no deja pagar

Escenario: Carrito con productos
  Dado un carrito con productos, del mismo restaurante o de otro
  Cuando el cliente repite el pedido
  Entonces se le pide confirmar que se reemplazarán
  Y si cancela, el carrito no cambia; si acepta, queda solo con los productos repetidos y sin cupón

Escenario: Confirmar sin nada disponible
  Dado un carrito con productos y un pedido sin ningún producto disponible
  Cuando el cliente intenta repetirlo
  Entonces se le explica sin pedir confirmación y el carrito no cambia

Escenario: Pedido en curso
  Dado un pedido que no está entregado ni cancelado
  Cuando el cliente abre su detalle
  Entonces no ve la opción "Repetir pedido" y, si se intenta por fuera de la pantalla, se rechaza

Escenario: Pedido ajeno
  Dado un pedido de otro cliente
  Cuando alguien intenta repetirlo
  Entonces se responde 404 y ningún carrito cambia

### Fuera de alcance
- Volver a aplicar el cupón usado: se aplica de nuevo en el resumen.
- Usar la dirección del pedido original.
- Pagar directamente sin pasar por el carrito.

## Supuestos
- "En curso" incluye el pedido sin pagar; "Anteriores" son los entregados y cancelados.
- Solo se repiten pedidos entregados o cancelados.
- La dirección para repetir se elige junto al botón "Repetir pedido"; por defecto, la principal. En celular el menú superior no la muestra fuera del catálogo.
- "Sin cobertura confirmada" significa que el mapa confirmó que no la hay; si no se puede verificar, se permite como al agregar al carrito.
- La página se conserva en la dirección del navegador, para volver a ella desde el detalle.
- No se escriben pruebas automatizadas (CLAUDE.md): cada criterio se verifica con la aplicación corriendo.
