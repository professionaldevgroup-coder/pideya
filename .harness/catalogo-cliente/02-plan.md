# Plan: Catálogo del cliente

## Archivos
Rutas de backend relativas a `backend/src/main/java/com/juanfedevmaster/app/pideya/`; las de frontend, a `frontend/src/`.

| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `restaurantes/controller/CatalogoController.java` | Los dos endpoints del cliente, documentados en Swagger |
| Crear | `restaurantes/service/CatalogoService.java` | Une restaurantes, cobertura y menú; oculta y ordena |
| Crear | `restaurantes/dto/RestauranteCatalogoDto.java` | Datos públicos del restaurante y si está abierto |
| Crear | `restaurantes/dto/CatalogoResponse.java` | Restaurante más `estadoCobertura`, `distanciaKm` y `costoEnvio` |
| Crear | `restaurantes/dto/MenuCatalogoResponse.java` | `CatalogoResponse` más sus categorías |
| Modificar | `restaurantes/service/RestauranteService.java` | `listarParaCatalogo()` y `consultarParaCatalogo(id)`, solo activos |
| Modificar | `restaurantes/service/MenuService.java` | `consultarPublico(restauranteId)`, sin categorías vacías |
| Crear | `features/restaurantes/catalogoApi.ts` | Tipos y llamadas |
| Crear | `features/restaurantes/CatalogoPage.tsx` | Dirección, búsqueda, filtro y lista |
| Crear | `features/restaurantes/MenuRestaurantePage.tsx` | Menú por categorías |
| Crear | `features/restaurantes/filtrarRestaurantes.ts` | Función pura de búsqueda y filtro |
| Modificar | `features/restaurantes/restaurantes.css` | Estilos de filtro, tarjetas y "Agotado" |
| Modificar | `App.tsx` | `/cliente` es el catálogo; nueva ruta `/cliente/restaurantes/:id` |
| Modificar | `features/direcciones/DireccionesPage.tsx` | Quitar "Ver cobertura" y abrir el formulario con `?nueva` |
| Modificar | `features/direcciones/direccionesApi.ts` | Quitar `consultarCobertura` y exportar los estados |
| Borrar | `features/direcciones/Cobertura.tsx` | La reemplaza el catálogo |
| Borrar | `features/acceso/PaginaRol.tsx` | Queda sin uso |

## Diseño

### API
| Endpoint | Respuesta |
|---|---|
| `GET /api/cliente/restaurantes?direccionId=` | 200 lista; 404 dirección ajena o inexistente |
| `GET /api/cliente/restaurantes/{id}?direccionId=` | 200 menú; 404 restaurante suspendido o inexistente, o dirección ajena |

- La lista excluye `SIN_COBERTURA` y `SIN_RUTA`, incluye `SIN_VERIFICAR`, y va con los abiertos primero y por nombre.
- En el menú, `direccionId` es opcional. Sin él no hay cobertura, distancia ni costo.
- La cobertura y el envío salen de `CoberturaService.calcular`, que ya guarda distancias y hace como máximo una petición.
- `CatalogoService` no abre transacción, para no retener la conexión mientras responde openrouteservice. `abierto` se calcula en `RestauranteService`, con el `Clock` y la hora de Bogotá.
- `/api/cliente/**` ya exige rol cliente. No cambia la seguridad ni hay migración.

### Pantallas
- La dirección elegida va en la URL (`?direccion=`). Por defecto es la principal. Se conserva al abrir el menú y al volver, y no cambia la principal.
- Sin direcciones: explicación y botón "Registrar mi primera dirección".
- Búsqueda y filtro se aplican en el navegador, sin otra consulta. Se comparan nombre y tipo sin tildes ni mayúsculas.
- Tres mensajes distintos:
  - Ninguno llega: "Ningún restaurante entrega en esta dirección."
  - Filtro vacío: "No hay resultados para tu búsqueda."
  - Sin verificar: "No pudimos verificar la cobertura.", con botón "Reintentar". Esos restaurantes van en un grupo aparte.
- Cada pantalla maneja carga, error y vacío con `useDatos`.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo, más build y lint.

| Historia | Cómo |
|---|---|
| HU-01 | API: lista, orden, cambio de dirección, sin cobertura, suspendido, roles, dirección ajena. Horario: ajustando el de un restaurante de ejemplo y restaurándolo |
| HU-01, fallo de mapas | Servicio simulado temporal en otro puerto, como en la funcionalidad anterior |
| HU-02 | Script temporal sobre `filtrarRestaurantes.ts`, con "arepas maria" |
| HU-03 | API: categorías, agotado, categoría y menú vacíos, 404, sin cobertura, roles |
| Pantallas | En el navegador, si hay uno disponible; si no, queda reportado como no verificado |

Los datos temporales se borran o restauran al terminar.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- `CatalogoService` usa servicios de `direcciones`, que a su vez usa `RestauranteService`. Los dos módulos quedan relacionados en ambos sentidos, sin ciclo entre clases. La alternativa es unir las dos respuestas en el frontend, que es más código y deja allí la regla de qué ocultar.
- La pantalla no puede responder un 404 HTTP por ser una SPA: lo responde la API y la pantalla muestra "El restaurante no existe".
- Hay cambios sin commit de las funcionalidades anteriores en esta rama; el diff saldrá mezclado.
- Sin preguntas abiertas.
