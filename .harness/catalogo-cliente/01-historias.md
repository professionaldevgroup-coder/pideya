# Historias: Catálogo del cliente

## HU-01: Ver los restaurantes que llegan a mi dirección
Como cliente, quiero ver los restaurantes que llegan a mi dirección y si están abiertos, para elegir dónde pedir.

### Criterios de aceptación
Escenario: Catálogo con la dirección principal
  Dado un cliente con una dirección principal
  Cuando entra a su inicio
  Entonces ve los restaurantes activos con cobertura en esa dirección
  Y de cada uno nombre, descripción, tipo de comida con su ícono, si está abierto o cerrado, distancia, costo de envío y pedido mínimo

Escenario: Orden
  Dado restaurantes abiertos y cerrados con cobertura
  Cuando ve el catálogo
  Entonces aparecen primero los abiertos y luego los cerrados, cada grupo por nombre

Escenario: Abierto o cerrado según la hora de Bogotá
  Dado un restaurante con horario, incluido uno que pasa de la medianoche
  Cuando el cliente consulta en la hora exacta de apertura
  Entonces lo ve abierto
  Y en la hora exacta de cierre, o en un día sin horario, lo ve cerrado

Escenario: Cambiar de dirección
  Dado un cliente con dos o más direcciones
  Cuando elige otra en el catálogo
  Entonces la lista, las distancias y los costos corresponden a la dirección elegida
  Y su dirección principal no cambia

Escenario: Sin direcciones
  Dado un cliente sin direcciones
  Cuando entra a su inicio
  Entonces ve un mensaje que explica que necesita una dirección para ver restaurantes
  Y un botón para registrar la primera

Escenario: Sin cobertura o sin ruta
  Dado un restaurante que no llega a la dirección elegida o no tiene ruta hasta ella
  Cuando ve el catálogo
  Entonces ese restaurante no aparece

Escenario: Ningún restaurante llega
  Dado una dirección a la que no llega ningún restaurante activo
  Cuando ve el catálogo
  Entonces ve un mensaje que lo dice y le sugiere cambiar de dirección

Escenario: El servicio de mapas falla
  Dado que no se puede verificar la cobertura de un restaurante
  Cuando ve el catálogo
  Entonces ese restaurante aparece aparte, con el aviso de que no se pudo verificar y sin costo de envío
  Y los ya verificados se muestran normal

Escenario: No se pudo verificar ninguno
  Dado que no se puede verificar la cobertura de ningún restaurante que podría llegar
  Cuando ve el catálogo
  Entonces ve el aviso de que no se pudo verificar y puede reintentar
  Y no ve el mensaje de que ningún restaurante llega

Escenario: Restaurante suspendido
  Dado un restaurante suspendido
  Cuando ve el catálogo
  Entonces no aparece

Escenario: Sin permiso y dirección ajena
  Dado un restaurante, un administrador o un visitante
  Cuando intenta ver el catálogo
  Entonces se rechaza
  Y si cliente1 pide el catálogo con una dirección de cliente2, se responde como si no existiera

### Fuera de alcance
- Carrito y pedidos.
- Tiempo estimado de entrega, calificaciones, fotos, favoritos y paginación.

## HU-02: Buscar y filtrar restaurantes
Como cliente, quiero buscar por nombre y filtrar por tipo de comida, para encontrar rápido lo que se me antoja.

### Criterios de aceptación
Escenario: Buscar por texto
  Dado el catálogo con restaurantes
  Cuando escribe parte de un nombre o de un tipo de comida, sin importar mayúsculas ni tildes
  Entonces ve solo los restaurantes cuyo nombre o tipo de comida coincide
  Y "arepas maria" encuentra "Arepas María"

Escenario: Filtrar por tipo de comida
  Dado restaurantes de varios tipos
  Cuando elige un tipo
  Entonces ve solo los de ese tipo
  Y puede volver a "Todos"

Escenario: Búsqueda y filtro juntos
  Dado un texto escrito y un tipo elegido
  Cuando ve la lista
  Entonces cada restaurante cumple las dos condiciones

Escenario: Sin coincidencias
  Dado una búsqueda o filtro sin resultados
  Cuando ve la lista
  Entonces ve que no hay resultados para esa búsqueda o filtro, distinto del mensaje de cobertura
  Y puede limpiar la búsqueda y el filtro

Escenario: Texto en blanco
  Dado el campo con solo espacios
  Cuando ve la lista
  Entonces ve todos, como sin búsqueda

### Fuera de alcance
- Buscar por nombre de producto y sugerencias al escribir.

## HU-03: Ver el menú por categorías
Como cliente, quiero ver el menú de un restaurante por categorías, para decidir qué pedir.

### Criterios de aceptación
Escenario: Menú
  Dado un restaurante del catálogo
  Cuando lo abre
  Entonces ve sus datos, si está abierto, el envío y el pedido mínimo
  Y sus categorías por nombre, cada una con sus productos por nombre, descripción y precio

Escenario: Producto agotado
  Dado un producto no disponible
  Cuando ve el menú
  Entonces aparece señalado como "Agotado"

Escenario: Categoría vacía
  Dado una categoría sin productos
  Cuando ve el menú
  Entonces esa categoría no aparece

Escenario: Menú vacío
  Dado un restaurante activo sin productos
  Cuando abre su menú
  Entonces ve un mensaje que lo dice

Escenario: Restaurante cerrado
  Dado un restaurante cerrado
  Cuando abre su menú
  Entonces puede verlo completo, con el aviso de que está cerrado

Escenario: Sin cobertura, por enlace directo
  Dado un restaurante que no llega a la dirección elegida
  Cuando abre su menú con el enlace
  Entonces lo ve, con el aviso de que no llega a esa dirección y sin costo de envío

Escenario: Sin direcciones guardadas
  Dado un cliente sin direcciones
  Cuando abre el menú de un restaurante activo
  Entonces lo ve sin cobertura ni costo de envío
  Y un botón para registrar la primera dirección

Escenario: Restaurante suspendido o inexistente
  Dado un restaurante suspendido o que no existe
  Cuando intenta abrir su menú
  Entonces la API responde 404
  Y la pantalla dice que el restaurante no existe, con un enlace al catálogo

Escenario: Sin permiso
  Dado un restaurante, un administrador o un visitante
  Cuando intenta ver el menú del catálogo
  Entonces se rechaza

### Fuera de alcance
- Agregar al carrito.

## Supuestos
- Sin dirección guardada no hay catálogo, porque todo depende de la cobertura.
- Los restaurantes sin cobertura se ocultan en vez de mostrarse deshabilitados.
- Los cerrados se muestran y se puede ver su menú.
- El catálogo reemplaza la lista temporal de cobertura de "Mis direcciones".
- El estado abierto o cerrado se calcula al cargar; no se actualiza solo mientras la pantalla está abierta.
- No se agregan datos de ejemplo: sirven los restaurantes ya cargados.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
