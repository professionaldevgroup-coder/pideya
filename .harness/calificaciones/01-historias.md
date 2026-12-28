# Historias: Calificaciones

## HU-01: Calificar un pedido entregado
Como cliente, quiero calificar un pedido que ya recibí, para contar cómo me fue.

### Criterios de aceptación
Escenario: Calificar con comentario
  Dado un pedido propio entregado y sin calificar
  Cuando el cliente abre su detalle, elige de 1 a 5, escribe un comentario y envía
  Entonces ve su puntaje, comentario y fecha, y el formulario desaparece

Escenario: Sin comentario
  Dado un pedido propio entregado y sin calificar
  Cuando envía solo el puntaje, o un comentario de puros espacios
  Entonces la calificación se guarda sin comentario

Escenario: Puntaje inválido
  Dado un pedido propio entregado
  Cuando se envía sin puntaje, con 0, con 6 o con un valor no entero como 4,5
  Entonces se responde 400 con un mensaje claro y no se guarda nada

Escenario: Comentario demasiado largo
  Dado un comentario de 301 caracteres, sin contar espacios al inicio y al final
  Cuando el cliente envía
  Entonces se rechaza indicando el máximo de 300, sin perder lo escrito

Escenario: Una sola vez
  Dado un pedido ya calificado
  Cuando se intenta calificar otra vez, aun con dos envíos al mismo tiempo
  Entonces queda una sola calificación, la primera, y el otro intento responde 409
  Y la base de datos impide que haya dos del mismo pedido

Escenario: Pedido no entregado
  Dado un pedido en cualquier estado distinto de entregado, incluido cancelado
  Cuando el cliente abre su detalle
  Entonces no ve la opción de calificar y, si se intenta por fuera de la pantalla, se responde 409

Escenario: Entrega con el detalle abierto
  Dado el detalle de un pedido en camino
  Cuando el pedido queda entregado
  Entonces la opción de calificar aparece sin recargar

Escenario: Pedido ajeno
  Dado un pedido de otro cliente
  Cuando alguien intenta calificarlo o consultar su calificación
  Entonces se responde 404 y no cambia nada
  Y sin sesión, o con otro rol, se rechaza

### Fuera de alcance
- Editar o borrar una calificación.
- Calificar productos o la moto por separado.
- Pedir la calificación por notificación o correo.

## HU-02: Leer los comentarios de un restaurante
Como cliente, quiero leer lo que opinaron otros, para decidir si pido ahí.

### Criterios de aceptación
Escenario: Lista pública y anónima
  Dado un restaurante con comentarios
  Cuando cualquier cliente abre su página
  Entonces ve cada comentario solo con sus estrellas y su fecha, sin hora, nombre ni número de pedido
  Y la respuesta del servidor tampoco trae esos datos

Escenario: De 10 en 10
  Dado un restaurante con 23 comentarios
  Cuando recorre las páginas
  Entonces ve 10, 10 y 3, del más reciente al más antiguo, sin repetir ni omitir
  Y con 10 o menos no hay controles de página

Escenario: Página que no existe
  Dado un número de página menor que 1 o no numérico
  Cuando se consulta
  Entonces se responde 400; si es mayor que la última, llega una lista vacía

Escenario: Sin comentarios
  Dado un restaurante sin comentarios
  Cuando el cliente abre su página
  Entonces ve "Todavía no hay comentarios"

Escenario: HTML en el comentario
  Dado un comentario con etiquetas HTML o un script
  Cuando alguien lo ve
  Entonces aparece como texto y nada se ejecuta
  Y los saltos de línea se conservan

Escenario: Restaurante suspendido
  Dado un restaurante suspendido o inexistente
  Cuando un cliente consulta sus comentarios
  Entonces se responde 404

Escenario: Error al consultar
  Dado que los comentarios no se pueden consultar
  Cuando el cliente abre la página
  Entonces ve el error, puede reintentar y el menú sigue funcionando

## HU-05: Ver los comentarios de mi restaurante
Como restaurante, quiero leer los comentarios que recibo, para saber qué mejorar.

### Criterios de aceptación
Escenario: Mis comentarios
  Dado un restaurante con la sesión iniciada
  Cuando abre "Mi restaurante"
  Entonces ve su promedio, la cantidad y los comentarios, paginados igual que los ve el cliente
  Y no sabe quién los escribió ni de qué pedido son

Escenario: Solo los propios
  Dado dos restaurantes
  Cuando cada uno consulta
  Entonces solo ve los suyos, incluso si está suspendido
  Y sin sesión, o con otro rol, se rechaza

### Fuera de alcance
- Responder comentarios.
- Ver la calificación dentro del detalle de un pedido: revelaría quién la escribió.

## HU-03: Ver el promedio de cada restaurante
Como cliente, quiero ver el promedio de un restaurante, para elegir mejor.

### Criterios de aceptación
Escenario: En el catálogo y en el menú
  Dado un restaurante con calificaciones de 5, 4 y 4
  Cuando el cliente ve el catálogo o el menú del restaurante
  Entonces ve 4,3 y que son 3 calificaciones

Escenario: La mitad redondea hacia arriba
  Dado un restaurante con promedio exacto de 4,25
  Cuando el cliente lo ve
  Entonces ve 4,3

Escenario: Sin calificaciones
  Dado un restaurante sin calificaciones
  Cuando el cliente lo ve
  Entonces dice "Sin calificaciones", no 0

Escenario: Promedio al día
  Dado un restaurante con un 5
  Cuando otro cliente le califica un pedido con 2
  Entonces al volver al catálogo se ve 3,5 y 2 calificaciones

### Fuera de alcance
- Ordenar el catálogo por calificación.

## HU-04: Filtrar el catálogo por calificación
Como cliente, quiero ver solo restaurantes con cierto puntaje mínimo, para descartar los demás.

### Criterios de aceptación
Escenario: Puntaje mínimo
  Dado restaurantes que muestran 4,5, con 3,9 y sin calificaciones
  Cuando el cliente filtra "4 o más"
  Entonces solo ve el de 4,5
  Y las opciones son "Todas", "3 o más" y "4 o más"

Escenario: Límite
  Dado un restaurante que muestra 4,0
  Cuando filtra "4 o más"
  Entonces aparece

Escenario: Combinado
  Dado texto de búsqueda, tipo de comida y "Solo abiertos" activos
  Cuando agrega el filtro por calificación
  Entonces solo ve los que cumplen todos

Escenario: Sin resultados y limpiar
  Dado que ningún restaurante cumple
  Cuando elige el filtro
  Entonces ve que no hay resultados y puede limpiar, lo que también quita este filtro

## Supuestos
- No hay plazo para calificar.
- La lista de comentarios solo trae calificaciones con comentario; el promedio y la cantidad cuentan todas.
- El administrador no modera comentarios.
- No se escriben pruebas automatizadas (CLAUDE.md): cada criterio se verifica con la aplicación corriendo.
