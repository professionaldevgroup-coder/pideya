# Plan: Calificaciones

`B` = `backend/src/main/java/com/juanfedevmaster/app/pideya`, `F` = `frontend/src/features`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V12__crear_calificaciones.sql` | Tabla `calificaciones` |
| Crear | `B/calificaciones/domain/Calificacion.java` | Entidad |
| Crear | `B/calificaciones/repository/CalificacionRepository.java` | Por pedido, página con comentario, sumas por restaurante |
| Crear | `B/calificaciones/service/CalificacionService.java` | Reglas, promedios y listas |
| Crear | `B/calificaciones/dto/` (`CalificacionRequest`, `CalificacionResponse`, `ComentariosResponse`, `PromedioDto`) | API |
| Crear | `B/calificaciones/controller/CalificacionController.java` | Calificar y consultar la propia; comentarios para el cliente |
| Crear | `B/calificaciones/controller/CalificacionRestauranteController.java` | Comentarios del restaurante propio |
| Modificar | `B/pedidos/service/PedidoService.java` | `restauranteDeEntregado(usuarioId, id)`: 404 ajeno, 409 no entregado |
| Modificar | `B/restaurantes/dto/CatalogoResponse.java` | `promedio` (nulo sin calificaciones) y `cantidadCalificaciones` |
| Modificar | `B/restaurantes/service/CatalogoService.java` | Agregar los promedios al catálogo y al menú |
| Crear | `F/calificaciones/calificacionesApi.ts` | Llamadas y validación de respuestas |
| Crear | `F/calificaciones/Calificacion.tsx` | Formulario o calificación ya hecha |
| Crear | `F/calificaciones/Comentarios.tsx` | Lista paginada; la usan cliente y restaurante |
| Crear | `F/calificaciones/Estrellas.tsx`, `calificaciones.css` | Estrellas (Lucide) y estilos |
| Modificar | `F/pedidos/ComprobantePage.tsx` | Mostrar `Calificacion` si está entregado |
| Modificar | `F/restaurantes/MenuRestaurantePage.tsx` | Sección de comentarios debajo del menú |
| Modificar | `F/restaurantes/MiRestaurantePage.tsx` | Promedio y comentarios |
| Modificar | `F/restaurantes/catalogoApi.ts`, `FichaRestaurante.tsx`, `formatos.ts` | Mostrar "4,3 (3)" o "Sin calificaciones" |
| Modificar | `F/restaurantes/filtrarRestaurantes.ts`, `CatalogoPage.tsx`, `restaurantes.css` | Filtro "Todas", "3 o más", "4 o más" |

## Diseño
**Tabla:** `pedido_id` único (una calificación por pedido), `restaurante_id`, `puntaje INTEGER CHECK 1..5`, `comentario VARCHAR(300)` nulo, `creada_en TIMESTAMPTZ`.

**API**
| Método y ruta | Respuesta |
|---|---|
| `POST /api/cliente/pedidos/{id}/calificaciones` | 201; 400, 404, 409 |
| `GET /api/cliente/pedidos/{id}/calificaciones` | Lista con 0 o 1; 404 |
| `GET /api/cliente/restaurantes/{id}/calificaciones?pagina=` | Comentarios; 400, 404 |
| `GET /api/restaurante/calificaciones?pagina=` | Promedio, cantidad y comentarios propios; 400, 404 |

- Cada comentario público trae solo `puntaje`, `comentario` y `fecha` (día de Bogotá), sin identificadores.
- `puntaje` entra como `BigDecimal` con `@Digits(fraction = 0)`: con `Integer`, Jackson convertiría 4,5 en 4.
- El comentario se recorta antes de validar; vacío se guarda nulo.
- Duplicado: consulta previa y, para dos envíos simultáneos, la restricción única convertida en 409.
- Promedio: suma / cantidad con `RoundingMode.HALF_UP` a un decimal, en el backend. El frontend filtra sobre ese valor.
- La calificación va en un endpoint aparte de `PedidoResponse` para no crear una dependencia circular entre `pedidos` y `calificaciones`.
- Sin cambios en seguridad: las rutas ya quedan cubiertas por el prefijo de rol.

## Verificación por criterio
No hay pruebas automatizadas (CLAUDE.md). Se corren build del backend, lint y build del frontend, y se verifica con la aplicación arriba:

| Historia | Cómo |
|---|---|
| HU-01 | Pedidos llevados hasta entregado; peticiones válidas, inválidas, repetidas, simultáneas y ajenas |
| HU-02, HU-05 | Peticiones con ambos clientes y restaurantes; revisar el JSON; comentario con HTML |
| HU-03, HU-04 | Catálogo y menú antes y después de calificar; filtro combinado en pantalla |

Lo que necesite muchos datos (tercera página, 4,25 exacto, 4,0 en el límite) se verifica solo si alcanzan los pedidos de ejemplo; si no, queda reportado como no verificado.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- La verificación crea pedidos y calificaciones en la base local `pideya` con los usuarios de ejemplo. Las calificaciones no se borran.
- La migración se agrega solo con el puerto 8080 libre.
- Anonimato limitado: con pocos pedidos, el restaurante puede deducir el autor por la fecha.
- Pregunta: ¿la lista muestra solo calificaciones con comentario (propuesto) o también las de solo estrellas?
