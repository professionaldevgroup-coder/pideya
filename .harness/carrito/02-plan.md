# Plan: Carrito

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | backend/src/main/resources/db/migration/V5__crear_carrito.sql | Tablas `carritos` y `lineas_carrito` |
| Crear | B/carrito/domain/Carrito.java, LineaCarrito.java | Reglas: sumar líneas, tope de 50, unir notas, cambiar de restaurante |
| Crear | B/carrito/domain/EstadoLinea.java | DISPONIBLE, AGOTADO, ELIMINADO, NO_DISPONIBLE |
| Crear | B/carrito/repository/CarritoRepository.java | Carrito por usuario |
| Crear | B/carrito/service/CarritoService.java | Validaciones, cobertura, subtotal y mínimo |
| Crear | B/carrito/controller/CarritoController.java | Endpoints y Swagger |
| Crear | B/carrito/dto/AgregarProductoRequest.java, LineaRequest.java, CarritoResponse.java, LineaCarritoResponse.java | Entradas y salidas |
| Crear | B/restaurantes/dto/ProductoCarritoDto.java, RestauranteCarritoDto.java | Datos que carrito pide a restaurantes |
| Modificar | B/restaurantes/service/MenuService.java | `consultarProductos(ids)` |
| Modificar | B/restaurantes/service/RestauranteService.java | `consultarParaCarrito(id)`, también suspendidos |
| Crear | F/features/carrito/carritoApi.ts | Tipos y llamadas |
| Crear | F/features/carrito/CarritoPage.tsx | Pantalla del carrito |
| Crear | F/features/carrito/AgregarProducto.tsx | Nota, botón y confirmación de cambio de restaurante |
| Crear | F/features/carrito/carrito.css | Estilos |
| Modificar | F/features/restaurantes/MenuRestaurantePage.tsx | Usar `AgregarProducto` |
| Modificar | F/features/acceso/Encabezado.tsx | Enlace "Mi carrito" para el cliente |
| Modificar | F/App.tsx | Ruta `/cliente/carrito` |

## Diseño

### Datos
- `carritos`: `id`, `usuario_id` único, `restaurante_id`.
- `lineas_carrito`: `id`, `carrito_id`, `producto_id` (`ON DELETE SET NULL`), `nombre_producto`, `precio_agregado`, `cantidad` (1 a 50), `nota` (200, vacía si no hay). Único por carrito, producto y nota.
- Con `ON DELETE SET NULL` la línea de un producto eliminado se conserva y `MenuService.eliminarProducto` no cambia.
- El carrito se guarda completo con sus líneas; sin líneas, se borra.

### API (`/api/cliente/carritos/actual`)
| Método y ruta | Cuerpo | Respuestas |
|---|---|---|
| GET | | 200 (vacío si no hay) |
| POST `/lineas` | productoId, cantidad, nota, direccionId, vaciar | 200, 400, 404, 409 |
| PUT `/lineas/{id}` | cantidad, nota | 200, 400, 404, 409 |
| POST `/lineas/{id}/aceptacion-precio` | precio | 200, 400, 404, 409 |
| DELETE `/lineas/{id}` | | 200, 404 |
| DELETE | | 204 |

Todas devuelven además 401 y 403. El carrito sale siempre de la sesión, nunca de un identificador del cliente; una línea ajena da 404. La ruta va en plural por la convención.

### Reglas
- Agregar valida, en orden: producto existente y disponible, restaurante activo, dirección propia, cobertura (`CoberturaService.calcular`), restaurante del carrito y tope de 50.
- `SIN_COBERTURA` y `SIN_RUTA`: 409 con el motivo. `SIN_VERIFICAR`: se permite.
- Otro restaurante sin `vaciar`: 409 con `errores.restaurante` y el nombre del actual. El frontend confirma y reenvía con `vaciar: true`.
- La consulta a mapas queda fuera de toda transacción, como en `CatalogoService`.
- `cantidad` se recibe como número y se rechaza si tiene decimales, para que no se trunque.
- Precio, estado, valor, subtotal, `faltante` y `cumpleMinimo` se calculan en cada consulta. `precioAnterior` solo llega si el precio actual difiere de `precio_agregado`.
- "Entendido" envía el precio que el cliente vio: si coincide con el actual, queda como referencia; si no, 409. El pago usará esta referencia.
- El mínimo se cumple si subtotal >= pedido mínimo.

### Frontend
- Sin estado del carrito en el navegador: cada pantalla consulta con `useDatos` y cambia con `useEnvio`.
- Menú: cada producto disponible tiene nota y "Agregar". Sin botón si está agotado, no hay cobertura o no hay dirección, con el motivo visible.
- Carrito: carga, error y vacío; líneas, avisos, subtotal y mínimo. No calcula valores.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo.

| Historia | Cómo |
|---|---|
| HU-01 | API con `cliente1`: agregar, sumar, tope, notas, agotado, suspendido, cerrado, sin cobertura, sin verificar (mapas simulados), otros roles y visitante; pantalla del menú |
| HU-02 | API cambiando precio, disponibilidad y borrando un producto con un restaurante de ejemplo; `cliente2` contra líneas de `cliente1`; pantalla del carrito |
| HU-03 | API y pantalla: confirmar y cancelar |
| HU-04 | API: por debajo, igual, por encima y mínimo cambiado |
| HU-05 | Cerrar sesión, volver a entrar y abrir desde otra sesión |

Además: build del backend; lint, tipos y build del frontend. Los datos de ejemplo que se cambien se restauran.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- Dos peticiones simultáneas del mismo cliente pueden perder una suma; la restricción única evita líneas y carritos duplicados (409 "intenta de nuevo").
- El pago deberá validar otra vez precio, disponibilidad, horario, mínimo y cobertura.
- Sin preguntas abiertas.
