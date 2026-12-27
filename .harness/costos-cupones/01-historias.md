# Historias: Costos y cupones

## HU-01: Ver el resumen del pedido
Como cliente, quiero ver cuánto pagaré y cuánto tardará mi pedido, para decidir antes de pagar.

### Criterios de aceptación
Escenario: Resumen con cobertura
  Dado un carrito con productos disponibles y una dirección elegida con cobertura
  Cuando abre el resumen
  Entonces ve el restaurante, la dirección, los productos, el subtotal, el envío, el descuento, el total y el tiempo estimado
  Y el total es subtotal + envío - descuento

Escenario: Envío según la distancia de la ruta
  Dado las tarifas iniciales
  Cuando la ruta mide 2 km, 2,1 km, 3 km, 3,1 km u 8 km
  Entonces el envío es $3.000, $4.000, $4.000, $5.000 o $9.000, sin redondear antes la distancia

Escenario: El administrador cambia las tarifas
  Dado un resumen ya consultado
  Cuando el administrador cambia las tarifas y el cliente vuelve a abrirlo
  Entonces el envío y el total usan las tarifas nuevas

Escenario: Tiempo estimado
  Dado un tiempo de preparación de 20 minutos y una velocidad de 30 km/h
  Cuando la ruta mide 5 km
  Entonces ve un tiempo estimado de 30 minutos
  Y si el cálculo da una fracción de minuto, se redondea hacia arriba

Escenario: Cambiar de dirección
  Dado un cliente con varias direcciones
  Cuando elige otra en el resumen
  Entonces se actualizan la cobertura, el envío, el total y el tiempo estimado

Escenario: Sin cobertura
  Dado una dirección a más de la cobertura máxima (8,1 km con las tarifas iniciales) o sin ruta
  Cuando abre el resumen
  Entonces ve que el restaurante no entrega en esa dirección y que puede elegir otra
  Y ve el subtotal, pero no envío, total ni tiempo estimado

Escenario: No se pudo verificar la cobertura
  Dado que el servicio de mapas falla y la distancia no estaba guardada
  Cuando abre el resumen
  Entonces ve que no se pudo verificar la cobertura y un botón para reintentar
  Y el mensaje es distinto al de falta de cobertura
  Y ve el subtotal, pero no envío, total ni tiempo estimado

Escenario: Algo impide pedir
  Dado un restaurante cerrado, un subtotal menor que el pedido mínimo, una línea no disponible o un precio sin aceptar
  Cuando abre el resumen
  Entonces ve cada motivo y un enlace al carrito para corregirlo

Escenario: Carrito vacío
  Dado un cliente con el carrito vacío
  Cuando abre el resumen
  Entonces ve que está vacío y un enlace a los restaurantes

Escenario: Sin direcciones
  Dado un cliente sin direcciones
  Cuando abre el resumen
  Entonces ve que debe registrar una y un enlace para hacerlo

Escenario: Datos ajenos o sin permiso
  Dado un cliente que usa la dirección de otro, o un usuario que no es cliente
  Cuando pide el resumen
  Entonces en el primer caso se responde como si la dirección no existiera, y en el segundo se rechaza

### Fuera de alcance
- Pagar y crear el pedido.

## HU-02: Crear y consultar cupones
Como administrador, quiero crear cupones y ver su estado, para ofrecer promociones controladas.

### Criterios de aceptación
Escenario: Crear un cupón
  Dado un administrador
  Cuando guarda código, tipo, valor, compra mínima, fechas de inicio y fin, y cantidad de usos
  Entonces el cupón aparece en la lista con sus usos y su estado

Escenario: Tipos de cupón
  Dado el formulario
  Cuando elige porcentaje, valor fijo o envío gratis
  Entonces pide un porcentaje entero de 1 a 100, un valor entero en pesos mayor que 0, o ningún valor

Escenario: Código repetido
  Dado un cupón "PIDEYA10"
  Cuando crea otro con el código "pideya10" o " PideYa10 "
  Entonces se rechaza con el motivo

Escenario: Datos inválidos
  Dado el formulario
  Cuando guarda un código que no tiene entre 3 y 20 letras o números, un valor fuera de rango, una compra mínima negativa, un fin que no es posterior al inicio, o menos de 1 uso
  Entonces ve el motivo junto al campo y no se guarda

Escenario: Estado del cupón
  Dado cupones en distintas situaciones
  Cuando consulta la lista
  Entonces cada uno se muestra como programado, vigente, vencido, agotado o inactivo

Escenario: Sin cupones
  Dado que no hay cupones
  Cuando abre la pantalla
  Entonces ve que aún no hay y puede crear el primero

Escenario: Sin permiso
  Dado un cliente, un restaurante o un visitante
  Cuando intenta consultar o gestionar cupones
  Entonces se rechaza

### Fuera de alcance
- Cupones para un restaurante o un cliente específico.

## HU-03: Editar y desactivar cupones
Como administrador, quiero corregir o detener un cupón, para controlar una promoción en curso.

### Criterios de aceptación
Escenario: Editar
  Dado un cupón existente
  Cuando cambia sus datos por otros válidos
  Entonces se guardan y aplican desde la siguiente validación

Escenario: Límite por debajo de lo usado
  Dado un cupón con usos registrados
  Cuando pone una cantidad de usos menor que los ya registrados
  Entonces se rechaza con el motivo

Escenario: Código y tipo de un cupón usado
  Dado un cupón con usos registrados
  Cuando intenta cambiar su código o su tipo
  Entonces se rechaza con el motivo

Escenario: Desactivar y activar
  Dado un cupón activo
  Cuando lo desactiva
  Entonces ningún cliente puede aplicarlo hasta que lo active de nuevo

Escenario: Cupón inexistente
  Dado un cupón que no existe
  Cuando intenta editarlo o cambiar su estado
  Entonces ve que no existe

### Fuera de alcance
- Eliminar cupones: se desactivan, para conservar sus usos.

## HU-04: Aplicar un cupón
Como cliente, quiero aplicar un cupón en el resumen, para pagar menos.

### Criterios de aceptación
Escenario: Porcentaje
  Dado un subtotal de $22.500 y un cupón del 10 %
  Cuando lo aplica
  Entonces el descuento es $2.250 y el total baja en ese valor

Escenario: Porcentaje con fracción de peso
  Dado un cupón del 15 %
  Cuando el subtotal es $9.990 (da $1.498,50) o $9.996 (da $1.499,40)
  Entonces el descuento es $1.499 en ambos casos: se redondea al peso más cercano y la mitad hacia arriba

Escenario: Valor fijo mayor que el subtotal
  Dado un subtotal de $8.000 y un cupón de $10.000
  Cuando lo aplica
  Entonces el descuento es $8.000 y el cliente paga solo el envío

Escenario: Envío gratis
  Dado un cupón de envío gratis
  Cuando lo aplica
  Entonces el descuento es igual al envío y el subtotal no cambia

Escenario: Código con mayúsculas o espacios distintos
  Dado un cupón "PIDEYA10"
  Cuando escribe " pideya10 "
  Entonces se aplica

Escenario: Cupón rechazado
  Dado un cupón inexistente, inactivo, que aún no empieza, vencido, agotado, ya usado por el cliente o cuya compra mínima no se cumple
  Cuando intenta aplicarlo
  Entonces se rechaza con su motivo específico y el total no cambia
  Y si es por la compra mínima, el mensaje dice cuál es

Escenario: Límite de la compra mínima
  Dado un cupón con compra mínima de $20.000
  Cuando el subtotal, sin envío, es exactamente $20.000
  Entonces se aplica

Escenario: Límites de la vigencia
  Dado un cupón con fecha de inicio y de fin
  Cuando se aplica en el instante de inicio o en cualquier momento anterior al fin, en hora de Bogotá
  Entonces se acepta
  Y desde el instante de fin se rechaza por vencido

Escenario: Quitar o reemplazar
  Dado un cupón aplicado
  Cuando lo quita o aplica otro válido
  Entonces el descuento y el total se recalculan, con máximo un cupón a la vez
  Y si el nuevo se rechaza, se conserva el anterior

Escenario: Deja de ser válido
  Dado un cupón aplicado
  Cuando deja de cumplir una condición, por ejemplo al bajar el subtotal, y vuelve a abrir el resumen
  Entonces no hay descuento y ve el motivo
  Y si vuelve a cumplir, por ejemplo al subir el subtotal, el descuento se aplica otra vez

Escenario: Productos agotados o eliminados
  Dado un carrito de $25.000 con $10.000 en un producto que se agotó o se eliminó, y un cupón con compra mínima de $20.000
  Cuando abre el resumen
  Entonces el subtotal es $15.000, el cupón no descuenta y ve que no cumple la compra mínima

Escenario: Conservar el cupón
  Dado un cupón aplicado
  Cuando cierra el navegador y vuelve a entrar
  Entonces el resumen lo conserva, y se pierde si vacía el carrito

Escenario: Sin cobertura o sin verificar
  Dado un resumen sin costo de envío
  Cuando aplica un cupón válido
  Entonces queda aplicado y el total sigue sin mostrarse hasta que haya cobertura
  Y si es de envío gratis, se aclara que descontará el envío

### Fuera de alcance
- Combinar cupones y mostrar al cliente una lista de cupones disponibles.
- Registrar o devolver el uso, y la competencia por el último cupón: ver Supuestos.

## Supuestos
- **Tiempo estimado** = preparación + distancia de ruta ÷ velocidad de la moto. La preparación es un valor configurable nuevo, igual para todos los restaurantes, de 20 minutos. Se usan los 30 km/h reales, sin la aceleración de 10 veces, que es solo de la simulación.
- **Uso del cupón:** aplicarlo no lo gasta ni lo reserva. El uso se registrará al crear o pagar el pedido, que aún no existe. Aquí se deja la tabla de usos para validar "agotado" y "ya usado", con cupones de ejemplo en esos estados. Impedir que dos clientes obtengan el último y devolverlo al cancelar se harán con pedidos y pagos.
- Cada cliente puede usar un cupón una sola vez. Todo cupón tiene límite de usos.
- El cupón aplicado se guarda con el carrito, en el servidor.
- El administrador escribe fecha y hora de Bogotá; se guardan en UTC.
- Un cupón aplicado que deja de cumplir sale del cálculo, pero sigue guardado en el carrito hasta que el cliente lo quite, lo reemplace o vacíe el carrito.
- El resumen es una pantalla nueva a la que se llega desde el carrito. No muestra botón de pagar, porque esa función aún no existe.
- La gestión de tarifas por el administrador ya existe y no cambia.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
