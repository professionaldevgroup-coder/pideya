# Historias: Direcciones, cobertura y tarifas de envío

## HU-01: Ubicar una dirección en el mapa
Como cliente, quiero escribir mi dirección y verla en el mapa, para no tener que buscar el punto a mano.

### Criterios de aceptación
Escenario: Dirección encontrada
  Dado un cliente con sesión iniciada
  Cuando escribe una dirección y pide ubicarla
  Entonces ve hasta 5 resultados, el mapa se centra en el primero y lo marca
  Y puede elegir otro de los resultados

Escenario: Texto inválido
  Dado un cliente en el formulario
  Cuando pide ubicar un texto vacío, de menos de 5 o de más de 200 caracteres
  Entonces ve el motivo junto al campo
  Y no se hace la búsqueda

Escenario: Sin resultados
  Dado un cliente en el formulario
  Cuando la búsqueda no encuentra la dirección
  Entonces ve un mensaje que le dice que no se encontró
  Y puede marcar el punto tocando el mapa

Escenario: El servicio de mapas falla
  Dado que openrouteservice no responde, tarda demasiado o rechaza la consulta
  Cuando el cliente pide ubicar una dirección
  Entonces ve que la búsqueda no está disponible, sin detalles técnicos
  Y conserva lo que escribió y puede marcar el punto tocando el mapa

Escenario: Sin permiso
  Dado un restaurante, un administrador o un visitante
  Cuando intenta ubicar una dirección
  Entonces se rechaza

### Fuera de alcance
- Sugerencias mientras escribe y uso del GPS del dispositivo.
- Ubicar la dirección de los restaurantes: su punto se sigue marcando a mano.

## HU-02: Confirmar el punto y guardar la dirección
Como cliente, quiero confirmar o corregir el punto antes de guardar, para que el pedido llegue al lugar correcto.

### Criterios de aceptación
Escenario: Guardar con el punto confirmado
  Dado un punto marcado en el mapa
  Cuando el cliente lo confirma y guarda con nombre (por ejemplo, "Casa"), dirección e indicaciones opcionales
  Entonces la dirección aparece en su lista
  Y al abrirla de nuevo, el mapa muestra el punto confirmado

Escenario: Corregir el punto
  Dado un punto propuesto por la búsqueda
  Cuando el cliente toca otro lugar del mapa, lo confirma y guarda
  Entonces se guarda el punto corregido
  Y el texto de la dirección no cambia

Escenario: Punto sin confirmar
  Dado un cliente en el formulario
  Cuando no ha marcado un punto, o lo movió o buscó de nuevo después de confirmarlo
  Entonces no puede guardar hasta confirmarlo

Escenario: Datos inválidos
  Dado un punto confirmado
  Cuando guarda un nombre vacío o de más de 50 caracteres, una dirección vacía, de menos de 5 o de más de 200, unas indicaciones de más de 200, o coordenadas fuera de rango
  Entonces ve el motivo
  Y no se guarda nada

Escenario: Nombre repetido
  Dado un cliente con una dirección "Casa"
  Cuando guarda otra con el nombre "casa"
  Entonces ve el motivo
  Y no se guarda

### Fuera de alcance
- Comprobar que el texto y el punto coincidan: vale el punto.

## HU-03: Gestionar varias direcciones con una principal
Como cliente, quiero guardar varias direcciones y elegir la principal, para pedir más rápido.

### Criterios de aceptación
Escenario: Lista
  Dado un cliente con direcciones guardadas
  Cuando abre "Mis direcciones"
  Entonces ve de cada una nombre, dirección e indicaciones, con la principal de primera y señalada

Escenario: Lista vacía
  Dado un cliente sin direcciones
  Cuando abre "Mis direcciones"
  Entonces ve un mensaje que lo invita a agregar la primera

Escenario: Primera dirección
  Dado un cliente sin direcciones
  Cuando guarda una
  Entonces queda como principal

Escenario: Cambiar la principal
  Dado un cliente con dos o más direcciones
  Cuando marca otra como principal
  Entonces esa es la única principal

Escenario: Editar
  Dado una dirección guardada
  Cuando cambia sus datos o su punto y guarda
  Entonces ve los datos nuevos
  Y sigue siendo o no la principal, como antes

Escenario: Eliminar
  Dado una dirección guardada
  Cuando confirma que quiere eliminarla
  Entonces desaparece de la lista
  Y si era la principal y quedan otras, la más antigua pasa a ser la principal

Escenario: Dirección de otro cliente
  Dado cliente1 con sesión iniciada
  Cuando intenta ver, cambiar, eliminar o marcar como principal una dirección de cliente2
  Entonces se responde como si no existiera

### Fuera de alcance
- Límite de direcciones por cliente.

## HU-04: Configurar tarifas y cobertura
Como administrador, quiero configurar las tarifas por distancia y la cobertura máxima, para ajustar el servicio sin cambiar el código.

### Criterios de aceptación
Escenario: Valores iniciales
  Dado que nadie ha cambiado la configuración
  Cuando el administrador la abre
  Entonces ve tarifa base $3.000 hasta 2 km, $1.000 por km adicional o fracción y cobertura máxima de 8 km

Escenario: Guardar cambios
  Dado un administrador con sesión iniciada
  Cuando guarda valores válidos
  Entonces los ve al recargar
  Y la siguiente consulta de cobertura los usa

Escenario: Datos inválidos
  Dado un administrador en el formulario
  Cuando deja un campo vacío, escribe una tarifa con decimales, menor que $0 o mayor que $1.000.000, o una distancia menor que 0,1 km, mayor que 100 km o con más de un decimal
  Entonces ve el motivo junto al campo
  Y no cambia nada

Escenario: Cobertura menor que la distancia base
  Dado un administrador en el formulario
  Cuando guarda una cobertura máxima menor que la distancia incluida en la tarifa base
  Entonces ve el motivo
  Y no cambia nada

Escenario: Sin permiso
  Dado un cliente, un restaurante o un visitante
  Cuando intenta ver o cambiar la configuración
  Entonces se rechaza

### Fuera de alcance
- Tarifas por restaurante, zona u horario, historial de cambios y cupones.
- Los demás valores configurables: velocidad de la moto, tiempos y sesión.

## HU-05: Validar la cobertura de los restaurantes
Como cliente, quiero saber qué restaurantes llegan a mi dirección y cuánto cuesta el envío, para no armar un pedido que no me pueden entregar.

### Criterios de aceptación
Escenario: Con cobertura
  Dado un cliente con una dirección guardada y restaurantes activos
  Cuando consulta la cobertura de esa dirección
  Entonces, de cada restaurante cuya ruta mide como máximo la cobertura, ve que llega, la distancia de la ruta y el costo de envío

Escenario: Sin cobertura por la ruta
  Dado un restaurante cuya ruta es más larga que la cobertura máxima
  Cuando consulta
  Entonces ve que no llega a esa dirección y la distancia de la ruta
  Y no ve un costo de envío

Escenario: Sin cobertura por la línea recta
  Dado un restaurante cuya distancia en línea recta supera la cobertura máxima más 700 m
  Cuando consulta
  Entonces ve que no llega a esa dirección, sin distancia ni costo
  Y no se consulta la ruta a openrouteservice

Escenario: La línea recta solo descarta
  Dado un restaurante cuya distancia en línea recta no supera la cobertura máxima más 700 m
  Cuando consulta
  Entonces la distancia de la ruta decide si llega

Escenario: Costo según la distancia, con los valores iniciales
  Dado una ruta de <distancia>
  Cuando se calcula el envío, sin redondear antes la distancia
  Entonces el resultado es <resultado>

  | distancia | resultado |
  |---|---|
  | 0 km | $3.000 |
  | 2 km | $3.000 |
  | 2,001 km | $4.000 |
  | 2,1 km | $4.000 |
  | 3 km | $4.000 |
  | 3,1 km | $5.000 |
  | 8 km | $9.000 |
  | 8,001 km | sin cobertura |
  | 8,1 km | sin cobertura |

Escenario: Varios restaurantes
  Dado varios restaurantes sin distancia guardada
  Cuando consulta
  Entonces se hace una sola petición a openrouteservice

Escenario: Distancia guardada
  Dado una dirección y un restaurante ya consultados
  Cuando consulta de nuevo sin que cambie ninguno de los dos puntos
  Entonces ve el resultado sin una petición nueva, aunque openrouteservice no responda
  Y si el administrador cambió las tarifas o la cobertura, el resultado usa los valores nuevos

Escenario: Cambia un punto
  Dado una distancia guardada
  Cuando cambia el punto de la dirección o el del restaurante y se consulta de nuevo
  Entonces la distancia se calcula otra vez

Escenario: Sin ruta
  Dado un punto al que no se puede llegar por carretera
  Cuando consulta
  Entonces ve que no hay una ruta hasta esa dirección
  Y no ve distancia ni costo

Escenario: El servicio de mapas falla
  Dado que openrouteservice no responde, tarda demasiado o rechaza la consulta
  Cuando consulta y un restaurante no tiene distancia guardada
  Entonces ve que no se pudo verificar la cobertura de ese restaurante y que intente más tarde, no que no llega
  Y los restaurantes con distancia guardada muestran su resultado normal

Escenario: Restaurante suspendido
  Dado un restaurante suspendido
  Cuando consulta
  Entonces no aparece

Escenario: Dirección ajena
  Dado una dirección de otro cliente
  Cuando consulta su cobertura
  Entonces se responde como si no existiera

Escenario: Sin restaurantes activos
  Dado que no hay restaurantes activos
  Cuando consulta
  Entonces ve un mensaje que lo dice

### Fuera de alcance
- Catálogo, búsqueda, horario y menú para el cliente. La lista que se muestra aquí es temporal y mínima: nombre del restaurante y resultado.
- Impedir el pedido y guardar la ruta con él: lo harán el carrito y los pedidos con esta misma validación.
- Dibujar la ruta en el mapa.

## HU-06: Datos de ejemplo
Como estudiante, quiero direcciones ya cargadas, para probar la cobertura sin crearlas a mano.

### Criterios de aceptación
Escenario: Perfil local
  Dado el backend iniciado con el perfil local
  Cuando entra cliente1 o cliente2
  Entonces cliente1 ve dos direcciones, una con cobertura y otra sin cobertura, y una es la principal
  Y cliente2 ve una dirección propia, que es la principal

Escenario: Reinicio
  Dado que los datos ya se cargaron
  Cuando se reinicia el backend
  Entonces no se duplican ni pisan los cambios hechos por el cliente

### Fuera de alcance
- Datos de ejemplo de tarifas: los valores iniciales existen en cualquier perfil.

## Supuestos
- Si la búsqueda falla o no encuentra nada, el cliente puede marcar el punto a mano. No se inventa ningún dato: el punto lo pone el cliente.
- La búsqueda se limita a Colombia y prefiere resultados cercanos a Medellín, donde están los restaurantes de ejemplo.
- Se puede guardar una dirección sin cobertura, porque la cobertura depende de cada restaurante.
- La cobertura se consulta para todos los restaurantes activos a la vez, como lo hará el catálogo. La versión aprobada decía "uno a la vez"; cambia por las precisiones del usuario.
- La distancia en línea recta solo sirve para descartar. La cobertura y la tarifa usan la distancia de ruta.
- La distancia es la de la ruta en carro del restaurante a la dirección. Se muestra en km con hasta 3 decimales, para que 8,001 km no parezca 8 km.
- La distancia incluida en la tarifa base (2 km) también es configurable.
- La configuración es única para todo el sistema y un cambio aplica desde la siguiente consulta.
- Con el perfil local, si el cliente elimina una dirección de ejemplo, no reaparece al reiniciar mientras el archivo de datos no cambie.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
