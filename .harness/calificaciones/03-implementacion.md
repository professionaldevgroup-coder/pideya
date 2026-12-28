# Implementación: Calificaciones

## Hecho
HU-01 (calificar), HU-02 (comentarios públicos), HU-03 (promedio), HU-04 (filtro), HU-05 (comentarios del restaurante).

- El promedio de todo el catálogo sale en **una sola consulta** (`CalificacionRepository.sumar`, agrupada por restaurante).
- Datos de ejemplo: 12 pedidos entregados y calificados de La Hamburguesería (11 con comentario, promedio exacto 4,25). Arepas La Trasnochada queda sin calificaciones.

## Verificación
Build del backend, lint y build del frontend pasan. Sin pruebas automatizadas (CLAUDE.md).

Verificado con la aplicación corriendo (API y Chrome sin interfaz):
- Estados CREADO, PAGADO y CANCELADO responden 409; ajeno e inexistente 404; sin sesión 401; otro rol o sin CSRF 403.
- Puntaje ausente, nulo, 0, 6, 4,5 y texto: 400. Comentario de 301: 400 sin perder lo escrito. De 300 con espacios alrededor: se guarda. Solo espacios: queda vacío.
- Cinco envíos simultáneos: un 201 y cuatro 409, con la restricción única de la base actuando.
- Pedido repetido: es nuevo y se califica aparte.
- Lista anónima (solo puntaje, comentario y fecha), 10 por página, más reciente primero. HTML visible como texto, sin ejecutarse.
- 4,25 se muestra 4,3; un restaurante con 4,0 aparece en "4 o más"; sin calificaciones no aparece con filtro. Filtro combinado con nombre, tipo y "Solo abiertos".
- Restaurante suspendido: el cliente recibe 404 y el restaurante sigue viendo los suyos.
- El formulario aparece al entregarse sin recargar; error de comentarios con reintento sin afectar el menú; 360 px sin desplazamiento horizontal.
- Los datos de ejemplo no se duplican al ejecutarse de nuevo y no generan notificaciones.

## No verificado
- Un promedio como 3,95, que llega a 4,0 solo por redondeo.
- La consulta única se revisó en el código, no en el log de SQL.

## Desviaciones y observaciones
- El restaurante no ve la calificación en el detalle del pedido: revelaría al autor.
- `?pagina=abc` responde 400 con el detalle en inglés, igual que "Mis pedidos". La pantalla nunca lo envía.

## Cambios en la base local `pideya`
Migración V12 y datos de ejemplo aplicados. La verificación dejó los pedidos 333 a 336 (335 cancelado) y 3 calificaciones de `cliente1`: La Hamburguesería quedó con 4,0 (15, 13 con comentario), incluida una de 1 estrella con HTML de prueba. Horarios y estado de los restaurantes quedaron como estaban.
