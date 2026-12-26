# Historias: Restaurantes y menú

## HU-01: Registrar un restaurante
Como administrador, quiero registrar un restaurante con su cuenta de acceso, para que pueda publicar su menú.

### Criterios de aceptación
Escenario: Registro exitoso
  Dado un administrador con sesión iniciada
  Cuando envía nombre, descripción, tipo de comida, teléfono, dirección, pedido mínimo, punto en el mapa (opcional), y correo y contraseña inicial de la cuenta
  Entonces el restaurante aparece en la lista en estado "Suspendido"
  Y la cuenta creada puede iniciar sesión como restaurante y ver ese restaurante

Escenario: Datos inválidos
  Dado un administrador en el formulario
  Cuando deja vacío un campo obligatorio (el tipo de comida lo es), escribe un correo mal formado, un teléfono que no tiene entre 7 y 10 dígitos o una contraseña de menos de 8 o más de 72 caracteres, o un pedido mínimo con decimales, menor que $0 o mayor que $10.000.000
  Entonces ve el motivo junto al campo
  Y no se crea el restaurante ni la cuenta

Escenario: Nombre o correo repetido
  Dado un restaurante o una cuenta ya registrados
  Cuando registra otro con el mismo nombre o correo, sin distinguir mayúsculas
  Entonces ve el motivo
  Y no se crea nada

Escenario: Tipo de comida
  Dado un administrador en el formulario
  Cuando elige el tipo de comida
  Entonces escoge exactamente uno entre Hamburguesas, Pizza, Pollo, Comida típica, Arepas, Sushi, Saludable, Postres y Bebidas
  Y el restaurante se muestra con el ícono de ese tipo

Escenario: Sin permiso
  Dado un cliente, un restaurante o un visitante
  Cuando intenta registrar un restaurante
  Entonces se rechaza

### Fuera de alcance
- Buscar las coordenadas a partir de la dirección (módulo de direcciones).
- Que un restaurante se registre solo o cambie su tipo de comida.
- Filtrar por tipo de comida para el cliente.

## HU-02: Consultar y editar restaurantes
Como administrador, quiero ver los restaurantes y corregir sus datos, para mantenerlos al día.

### Criterios de aceptación
Escenario: Lista
  Dado que hay restaurantes registrados
  Cuando el administrador abre la sección
  Entonces ve de cada uno nombre, tipo de comida con su ícono, dirección, correo de la cuenta y estado

Escenario: Lista vacía
  Dado que no hay restaurantes
  Cuando abre la sección
  Entonces ve un mensaje que invita a registrar el primero

Escenario: Edición exitosa
  Dado un restaurante registrado
  Cuando guarda cambios válidos en nombre, descripción, tipo de comida, teléfono, dirección, pedido mínimo o punto en el mapa
  Entonces la lista y el restaurante muestran los datos nuevos

Escenario: Edición inválida
  Dado un restaurante registrado
  Cuando guarda datos inválidos o el nombre de otro restaurante
  Entonces ve el motivo
  Y no cambia nada

### Fuera de alcance
- Cambiar el correo o la contraseña de la cuenta, y eliminar restaurantes.

## HU-03: Activar y suspender restaurantes
Como administrador, quiero activar o suspender un restaurante, para controlar quién opera en PideYa.

### Criterios de aceptación
Escenario: Activar
  Dado un restaurante suspendido con ubicación, horario con al menos un día abierto y al menos un producto disponible
  Cuando el administrador lo activa
  Entonces queda en estado "Activo"

Escenario: Activación incompleta
  Dado un restaurante suspendido al que le falta la ubicación, el horario o un producto disponible
  Cuando el administrador intenta activarlo
  Entonces ve todo lo que falta
  Y sigue en estado "Suspendido"

Escenario: Restaurante activo sin horario
  Dado un restaurante activo
  Cuando deja todos sus días cerrados
  Entonces sigue en estado "Activo" y se considera cerrado, salvo que la franja del día anterior siga vigente

Escenario: Restaurante activo sin productos disponibles
  Dado un restaurante activo
  Cuando deja todos sus productos agotados o los elimina
  Entonces sigue en estado "Activo" y se muestra, pero no se le puede pedir
  Y su usuario ve el aviso "No tienes productos disponibles: no pueden hacerte pedidos."

### Fuera de alcance
- Motivo de la suspensión y avisos por correo.

## HU-04: Gestionar categorías
Como restaurante, quiero crear, renombrar y eliminar categorías, para organizar mi menú.

### Criterios de aceptación
Escenario: Crear y renombrar
  Dado un restaurante con sesión iniciada
  Cuando guarda una categoría con un nombre válido
  Entonces aparece en su menú con ese nombre

Escenario: Nombre inválido o repetido
  Dado un restaurante
  Cuando guarda un nombre vacío, de más de 60 caracteres o igual al de otra categoría suya
  Entonces ve el motivo
  Y no cambia nada

Escenario: Eliminar categoría vacía
  Dado una categoría sin productos
  Cuando la elimina
  Entonces desaparece del menú

Escenario: Eliminar categoría con productos
  Dado una categoría con productos
  Cuando intenta eliminarla
  Entonces la petición se rechaza con un conflicto (409) y ve que primero debe mover o eliminar sus productos
  Y la categoría y sus productos no cambian

Escenario: Categoría de otro restaurante
  Dado restaurante1 con sesión iniciada
  Cuando intenta ver, cambiar o eliminar una categoría de restaurante2
  Entonces se responde como si no existiera

### Fuera de alcance
- Ordenar categorías a mano.

## HU-05: Gestionar productos
Como restaurante, quiero crear, editar y eliminar productos, para mantener mi menú.

### Criterios de aceptación
Escenario: Crear y editar
  Dado un restaurante con al menos una categoría
  Cuando guarda un producto con categoría, nombre, descripción opcional y precio
  Entonces aparece en esa categoría, y uno nuevo queda disponible

Escenario: Datos inválidos
  Dado un restaurante
  Cuando guarda un nombre vacío o de más de 100 caracteres, una descripción de más de 500, o un precio vacío, con decimales, menor que $1 o mayor que $10.000.000
  Entonces ve el motivo junto al campo

Escenario: Nombre repetido
  Dado un restaurante con un producto
  Cuando guarda otro con el mismo nombre
  Entonces ve el motivo

Escenario: Eliminar
  Dado un producto propio
  Cuando confirma que quiere eliminarlo
  Entonces desaparece del menú

Escenario: Menú vacío
  Dado un restaurante sin categorías
  Cuando abre su menú
  Entonces ve un mensaje que invita a crear la primera categoría

Escenario: Producto o categoría de otro restaurante
  Dado restaurante1 con sesión iniciada
  Cuando intenta cambiar o eliminar un producto de restaurante2, o crear uno en su categoría
  Entonces se responde como si no existiera

### Fuera de alcance
- Imágenes, adicionales, variantes e inventario.

## HU-06: Cambiar la disponibilidad de un producto
Como restaurante, quiero marcar un producto como agotado o disponible, para no vender lo que no tengo.

### Criterios de aceptación
Escenario: Marcar agotado y volver a activar
  Dado un producto propio
  Cuando cambia su disponibilidad
  Entonces el menú muestra "Agotado" o "Disponible", también al recargar

### Fuera de alcance
- Reactivación programada.

## HU-07: Definir el horario
Como restaurante, quiero definir a qué horas abro cada día, para recibir pedidos solo cuando puedo atenderlos.

Cada día tiene una sola franja o está cerrado. Si la hora de cierre es menor que la de apertura, la franja termina al día siguiente. La apertura está incluida y el cierre no.

### Criterios de aceptación
Escenario: Guardar el horario
  Dado un restaurante con sesión iniciada
  Cuando marca los días que abre, con hora de apertura y de cierre
  Entonces ve el horario guardado, los días sin marcar como "Cerrado" y, en las franjas que cruzan la medianoche, que cierran al día siguiente

Escenario: Horario inválido
  Dado un día marcado como abierto
  Cuando falta una hora o la apertura y el cierre son iguales
  Entonces ve el motivo
  Y el horario no cambia

Escenario: Límites de una franja del mismo día
  Dado un horario de 08:00 a 20:00 para hoy
  Cuando consulta a las 08:00 o a las 19:59
  Entonces ve "Abierto ahora"
  Y a las 07:59 o a las 20:00 ve "Cerrado ahora"

Escenario: Franja que cruza la medianoche
  Dado un horario de 18:00 a 02:00 para el lunes y el martes cerrado
  Cuando consulta el lunes a las 18:00 o a las 23:59, o el martes a las 00:00 o a las 01:59
  Entonces ve "Abierto ahora"
  Y el lunes a las 17:59, o el martes a las 02:00 o a las 18:00, ve "Cerrado ahora"

Escenario: De domingo a lunes
  Dado un horario de 18:00 a 02:00 para el domingo y el lunes cerrado
  Cuando consulta el lunes a la 01:00
  Entonces ve "Abierto ahora"

Escenario: Hora de Bogotá
  Dado un equipo o servidor en otra zona horaria
  Cuando consulta si está abierto
  Entonces el resultado corresponde a la hora de Bogotá

### Fuera de alcance
- Varias franjas por día, abrir 24 horas y festivos.

## HU-08: Datos de ejemplo
Como estudiante, quiero restaurantes con menú ya cargados, para probar sin crearlos a mano.

### Criterios de aceptación
Escenario: Perfil local
  Dado el backend iniciado con el perfil local
  Cuando entran restaurante1 o restaurante2
  Entonces cada uno ve su restaurante activo, con categorías, productos (alguno agotado), horario, ubicación en Medellín y pedido mínimo
  Y uno de los dos tiene un horario que cruza la medianoche
  Y tienen tipos de comida distintos

Escenario: Reinicio
  Dado que los datos ya se cargaron
  Cuando se reinicia el backend
  Entonces no se duplican

Escenario: Sin el perfil local
  Dado el backend iniciado sin ese perfil
  Entonces los datos de ejemplo no se cargan

### Fuera de alcance
- Fotos y datos de pedidos.

## Supuestos
- La consulta y búsqueda de restaurantes por el cliente no está en esta funcionalidad.
- El pedido mínimo lo define el administrador al registrar o editar. Aplicarlo al pedido queda para el carrito.
- El punto es opcional al registrar, para que un restaurante pueda existir sin ubicación y se le exija al activar. Una vez marcado se puede mover, no quitar.
- Un restaurante activo no se suspende solo si deja de cumplir los requisitos.
- Mostrar el restaurante al cliente e impedir el pedido se implementarán con el catálogo y el carrito. Aquí solo se ven el estado y el aviso.
- Cada restaurante tiene una sola cuenta y cada cuenta un solo restaurante. El administrador la crea al registrarlo y le entrega la contraseña inicial.
- El punto del restaurante se marca a mano en el mapa; no se usa openrouteservice.
- Un restaurante nuevo nace suspendido hasta que el administrador lo activa.
- "Abierto ahora" solo depende del horario; la suspensión se muestra aparte.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
