# Historias: Carrito

## HU-01: Agregar productos al carrito
Como cliente, quiero agregar productos desde el menú, con una nota si la necesito, para armar mi pedido.

### Criterios de aceptación
Escenario: Agregar el primer producto
  Dado un cliente con el carrito vacío
  Cuando agrega un producto disponible desde el menú de un restaurante
  Entonces el carrito contiene ese producto con cantidad 1
  Y ve una confirmación y un acceso al carrito

Escenario: Repetir el mismo producto
  Dado un producto que ya está en el carrito sin nota
  Cuando lo agrega otra vez sin nota
  Entonces las cantidades se suman en la misma línea

Escenario: Tope de 50 al repetir
  Dado una línea con 50 unidades
  Cuando agrega otra vez el mismo producto con la misma nota
  Entonces se rechaza con un mensaje que indica el máximo y la cantidad sigue en 50

Escenario: Mismo producto con otra nota
  Dado un producto que ya está en el carrito
  Cuando lo agrega con una nota distinta
  Entonces aparece como una línea aparte

Escenario: Nota demasiado larga
  Dado una nota de más de 200 caracteres
  Cuando intenta agregar el producto
  Entonces se rechaza con un mensaje que indica el máximo

Escenario: Producto agotado o inexistente
  Dado un producto agotado, eliminado o de un restaurante suspendido
  Cuando intenta agregarlo
  Entonces se rechaza con el motivo y el carrito no cambia

Escenario: Restaurante cerrado
  Dado un restaurante cerrado
  Cuando agrega un producto disponible
  Entonces queda en el carrito
  Y ve el aviso de que el restaurante está cerrado

Escenario: Restaurante sin cobertura
  Dado un restaurante que no llega a la dirección elegida o no tiene ruta hasta ella
  Cuando intenta agregar un producto
  Entonces se rechaza, explica que no entrega en esa dirección y el carrito no cambia

Escenario: No se pudo verificar la cobertura
  Dado que el servicio de mapas no permite verificar la cobertura
  Cuando agrega un producto disponible
  Entonces queda en el carrito

Escenario: Sin direcciones
  Dado un cliente sin direcciones guardadas
  Cuando abre un menú
  Entonces no puede agregar productos
  Y ve que primero debe registrar una dirección

Escenario: Sin permiso
  Dado un restaurante, un administrador o un visitante
  Cuando intenta usar el carrito
  Entonces se rechaza

### Fuera de alcance
- Adiciones, tamaños u otras opciones del producto.

## HU-02: Cambiar y eliminar productos del carrito
Como cliente, quiero cambiar cantidades y notas o quitar productos, para dejar el pedido como lo quiero.

### Criterios de aceptación
Escenario: Ver el carrito
  Dado un carrito con productos
  Cuando lo abre
  Entonces ve el restaurante y, por cada línea, producto, nota, precio, cantidad y valor
  Y el subtotal

Escenario: Cambiar la cantidad
  Dado una línea del carrito
  Cuando cambia su cantidad a un número entre 1 y 50
  Entonces se actualizan el valor de la línea y el subtotal

Escenario: Cantidad inválida
  Dado una línea del carrito
  Cuando pide una cantidad de 0, negativa, con decimales o mayor que 50
  Entonces se rechaza y la cantidad no cambia

Escenario: Cambiar o borrar la nota
  Dado una línea del carrito
  Cuando edita o borra su nota
  Entonces la línea muestra la nota nueva o ninguna

Escenario: Eliminar un producto
  Dado un carrito con varias líneas
  Cuando elimina una
  Entonces desaparece y se actualiza el subtotal

Escenario: Vaciar o quedar vacío
  Dado un carrito con productos
  Cuando lo vacía, previa confirmación, o elimina la última línea
  Entonces ve que el carrito está vacío, con un enlace a los restaurantes

Escenario: Cambio de precio
  Dado un producto cuyo precio cambió desde que se agregó
  Cuando abre el carrito
  Entonces ve un aviso con el precio anterior y el nuevo
  Y el valor de la línea y el subtotal usan el nuevo

Escenario: Aceptar el precio nuevo
  Dado una línea con aviso de cambio de precio
  Cuando pulsa "Entendido"
  Entonces el precio actual queda como referencia y el aviso desaparece
  Y si el precio volvió a cambiar mientras tanto, se le avisa y debe aceptar de nuevo

Escenario: El precio vuelve al anterior
  Dado una línea con aviso sin aceptar
  Cuando el precio vuelve al que tenía de referencia
  Entonces el aviso desaparece

Escenario: Producto agotado o no disponible
  Dado un producto del carrito que se agotó o cuyo restaurante fue suspendido
  Cuando abre el carrito
  Entonces la línea sigue visible, marcada, no suma al subtotal y puede quitarla

Escenario: Vuelve a estar disponible
  Dado una línea marcada como agotada
  Cuando el producto vuelve a estar disponible y el cliente abre el carrito
  Entonces la línea se ve normal y suma otra vez al subtotal

Escenario: Producto eliminado del menú
  Dado un producto del carrito que el restaurante eliminó
  Cuando abre el carrito
  Entonces la línea sigue visible con su nombre, marcada como eliminada, no suma y puede quitarla

Escenario: Editar una línea para que quede igual a otra
  Dado dos líneas del mismo producto con notas distintas
  Cuando cambia una nota para que coincidan
  Entonces quedan en una sola línea con las cantidades sumadas
  Y si la suma pasa de 50, se rechaza y nada cambia

Escenario: Carrito de otro cliente
  Dado que cliente1 y cliente2 tienen carrito
  Cuando cliente1 intenta cambiar o eliminar una línea de cliente2
  Entonces se responde como si no existiera
  Y al consultar el carrito solo recibe el suyo

### Fuera de alcance
- Deshacer una eliminación.

## HU-03: Un solo restaurante por carrito
Como cliente, quiero que me avisen antes de perder mi carrito al pedir en otro restaurante, para no borrarlo por accidente.

### Criterios de aceptación
Escenario: Producto de otro restaurante
  Dado un carrito con productos de un restaurante
  Cuando agrega un producto de otro
  Entonces ve una pregunta que nombra el restaurante actual y avisa que se vaciará

Escenario: Confirmar
  Dado esa pregunta
  Cuando confirma
  Entonces el carrito queda solo con el producto nuevo

Escenario: Cancelar
  Dado esa pregunta
  Cuando cancela
  Entonces el carrito no cambia

### Fuera de alcance
- Varios carritos guardados a la vez.

## HU-04: Saber si cumplo el pedido mínimo
Como cliente, quiero saber cuánto me falta para el pedido mínimo, para completar el pedido antes de pagar.

### Criterios de aceptación
Escenario: Por debajo del mínimo
  Dado un subtotal menor que el pedido mínimo
  Cuando ve el carrito
  Entonces ve el mínimo y cuánto le falta

Escenario: Igual o superior
  Dado un subtotal igual o mayor que el pedido mínimo
  Cuando ve el carrito
  Entonces ve que ya cumple el mínimo

Escenario: El mínimo cambia
  Dado que el restaurante subió su pedido mínimo
  Cuando el cliente abre el carrito
  Entonces se evalúa contra el mínimo actual

### Fuera de alcance
- Bloquear el pago: se hará con la funcionalidad de pago.

## HU-05: Conservar el carrito
Como cliente, quiero encontrar mi carrito al volver, para no armarlo de nuevo.

### Criterios de aceptación
Escenario: Cerrar el navegador
  Dado un carrito con productos y notas
  Cuando cierra el navegador, vuelve y entra con su cuenta
  Entonces ve el mismo carrito

Escenario: Sesión expirada o cerrada
  Dado un carrito con productos
  Cuando la sesión expira o la cierra, y vuelve a entrar
  Entonces ve el mismo carrito

Escenario: Desde otro navegador
  Dado un carrito armado en un navegador
  Cuando entra en otro
  Entonces ve el mismo carrito

### Fuera de alcance
- Carrito para visitantes sin cuenta y vencimiento del carrito.

## Supuestos
- El carrito se guarda en el servidor, uno por cliente y asociado a su cuenta; el navegador no guarda nada de él.
- El pago usará esta misma aceptación del precio. Volver a agregar un producto no la cambia.
- A una línea agotada o eliminada no se le cambia cantidad ni nota: solo se puede quitar.
- Cantidad máxima por línea: 50. Nota máxima: 200 caracteres.
- El carrito no muestra envío, total ni tiempo estimado: van en el resumen, que es otra funcionalidad.
- La cobertura se valida al agregar, contra la dirección elegida en el menú. El carrito no queda atado a una dirección.
- Si el servicio de mapas no permite verificar la cobertura, se puede agregar; la cobertura se vuelve a validar al pagar.
- Con el restaurante cerrado se puede armar el carrito; el horario se valida al pagar.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
