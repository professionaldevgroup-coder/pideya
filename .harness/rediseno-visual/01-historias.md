# Historias: Rediseño visual del frontend

Referencia: `docs/design/` (la solicitud dice `docs/diseno`). Solo cambia el frontend.

## HU-01: Layout común y adaptable
Como usuario, quiero el mismo diseño a todo el ancho y con un menú según mi rol, para ubicarme en cualquier dispositivo.

### Criterios de aceptación
Escenario: Ancho completo
  Dado cualquier pantalla de la aplicación
  Cuando la veo entre 360 px y un monitor de escritorio
  Entonces ocupa todo el ancho y no hay desplazamiento horizontal de la página

Escenario: Menú según el rol
  Dado un usuario con sesión
  Cuando ve cualquier pantalla
  Entonces el menú superior muestra el logo, sus enlaces y el cierre de sesión
  Y el cliente ve Restaurantes, Mis direcciones, Mi cuenta y Carrito
  Y el restaurante ve Mi restaurante y Mi cuenta
  Y el administrador ve Restaurantes, Tarifas y Mi cuenta
  Y el enlace de la pantalla actual se distingue

Escenario: Menú en celular
  Dado una pantalla angosta
  Cuando pulso el botón de menú
  Entonces veo los enlaces de mi rol, incluido "Mis direcciones" para el cliente
  Y puedo recorrerlos con el teclado
  Y se cierran al tocar fuera, con Escape o al navegar

Escenario: Pantallas sin sesión
  Dado un visitante en ingreso, registro o recuperación de contraseña
  Cuando ve la pantalla
  Entonces tiene la cabecera con el logo, sin enlaces de rol

Escenario: Sin funciones inexistentes
  Dado cualquier rol
  Cuando ve el menú y las pantallas
  Entonces no hay enlaces ni botones de "Mis pedidos" ni de otras funciones que no existen

Escenario: Conservar el comportamiento
  Dado los mensajes, avisos, validaciones, confirmaciones y estados de carga, error y vacío actuales
  Cuando ocurre cada situación
  Entonces se muestran con el mismo texto

## HU-02: Catálogo como en el mockup
Como cliente, quiero un catálogo visual, para elegir restaurante rápido.

### Criterios de aceptación
Escenario: Cabecera del catálogo
  Dado un cliente con direcciones
  Cuando entra al catálogo
  Entonces elige la dirección y busca desde la cabecera

Escenario: Categorías
  Dado el catálogo
  Cuando pulsa un tipo de comida, con su ícono
  Entonces ve solo ese tipo
  Y al pulsarlo otra vez ve todos

Escenario: Solo abiertos
  Dado restaurantes abiertos y cerrados
  Cuando marca "Solo abiertos"
  Entonces ve solo los que la API entrega como abiertos, combinado con la búsqueda y el tipo

Escenario: Tarjetas
  Dado el catálogo
  Cuando lo ve en escritorio
  Entonces ve una cuadrícula con ícono, abierto o cerrado, nombre, tipo, distancia, envío y mínimo
  Y los cerrados se ven atenuados
  Y en celular ve una lista con el ícono a la izquierda

Escenario: Fila de categorías en celular
  Dado una pantalla angosta
  Cuando las categorías no caben
  Entonces se desplaza solo esa fila, no la página

## HU-03: Menú del restaurante con carrito a la vista
Como cliente, quiero ver mi carrito mientras elijo, para saber cuánto llevo.

### Criterios de aceptación
Escenario: Encabezado y categorías
  Dado el menú de un restaurante
  Cuando lo abre
  Entonces ve su ícono, nombre, estado, datos y pestañas de categorías
  Y al pulsar una pestaña llega a esa sección

Escenario: Productos
  Dado el menú
  Cuando lo ve
  Entonces cada producto es una tarjeta con "Agregar" ("+" en celular) y los agotados dicen "Agotado"
  Y puede agregar, editar o quitar una nota antes de agregar, con contador hasta 200

Escenario: Nota en el carrito
  Dado una línea disponible del carrito
  Cuando agrega, edita o quita su nota
  Entonces ve el contador hasta 200 y la línea queda actualizada

Escenario: Avisos del carrito
  Dado cambio de precio, producto agotado o eliminado, restaurante sin cobertura o mínimo pendiente
  Cuando ocurre
  Entonces ve el aviso actual, y el de precio conserva "Entendido"

Escenario: Carrito en escritorio
  Dado una pantalla de escritorio
  Cuando ve el menú
  Entonces el carrito aparece al lado, con líneas, notas, subtotal y pedido mínimo
  Y se actualiza al agregar

Escenario: Operar el carrito lateral
  Dado el carrito lateral
  Cuando usa "-", "+" o "Eliminar"
  Entonces se actualiza la línea y el subtotal
  Y los avisos de precio, agotado, eliminado y los rechazos se ven ahí mismo

Escenario: Barra en celular
  Dado un carrito con productos en una pantalla angosta
  Cuando ve el menú
  Entonces hay una barra inferior fija con las unidades y el subtotal, que lleva al carrito
  Y no tapa el último producto

Escenario: Contador
  Dado un cliente con productos en el carrito
  Cuando ve cualquier pantalla
  Entonces el botón Carrito muestra la cantidad de unidades

## HU-04: Demás pantallas con el mismo estilo
Como usuario, quiero que carrito, direcciones, mi restaurante, administración, tarifas, cuenta y acceso tengan el mismo estilo, para sentir una sola aplicación.

### Criterios de aceptación
Escenario: Estilo común
  Dado cada una de esas pantallas
  Cuando la ve
  Entonces usa los mismos colores, tipografía, tarjetas, botones y campos
  Y en escritorio aprovecha el ancho y en celular queda en una columna

Escenario: Mapas
  Dado una pantalla con mapa
  Cuando la ve en celular
  Entonces el mapa cabe en la pantalla, conserva la atribución y no tapa el menú

## Regla general
No se quita ni cambia ninguna función existente. Lo que no está en el mockup sigue su estilo.

## Fuera de alcance
- Backend, API y reglas de negocio.
- Mis pedidos, pago y calificaciones.
- Fotos de restaurantes o productos.

## Supuestos
- El mockup no cubre todas las pantallas: las demás siguen su estilo.
- "Mis direcciones" se agrega al menú aunque el mockup no lo muestre, porque hoy existe.
- El buscador y el selector de dirección de la cabecera son solo del cliente. Buscar fuera del catálogo lleva al catálogo.
- El buscador conserva la búsqueda actual por nombre o tipo de comida.
- El contador suma las cantidades de las líneas, incluidas las no disponibles.
- "-" con cantidad 1 queda deshabilitado; para quitar está "Eliminar".
- La pantalla completa del carrito se conserva; en celular es el destino de la barra.
- La nota de un producto se abre con un enlace "Agregar nota", para que la tarjeta se parezca al mockup.
- CLAUDE.md prohíbe pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
