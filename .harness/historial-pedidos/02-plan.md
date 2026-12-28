# Plan: Historial de pedidos

`B` = `backend/src/main/java/com/juanfedevmaster/app/pideya`, `F` = `frontend/src`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | B/pedidos/dto/PedidoResumenResponse.java | Fila de la lista: id, estado, restaurante, fecha (Bogotá), total |
| Crear | B/pedidos/dto/MisPedidosResponse.java | pedidos, pagina, totalPaginas |
| Crear | B/pedidos/dto/RepeticionRequest.java | direccionId, reemplazar |
| Crear | B/pedidos/dto/PedidoRepetibleDto.java | restauranteId y líneas, entre servicios |
| Crear | B/pedidos/service/RepeticionService.java | Toma el pedido propio y terminado y lo pasa al carrito |
| Crear | B/carrito/dto/ProductoRepetidoDto.java | productoId, nombre, precio pagado, cantidad, nota |
| Crear | B/carrito/dto/RepeticionResponse.java | noAgregados y cambiosPrecio |
| Modificar | B/pedidos/repository/PedidoRepository.java | Consulta paginada con el orden pedido |
| Modificar | B/pedidos/service/PedidoService.java | `listar` y `consultarParaRepetir` |
| Modificar | B/pedidos/controller/PedidoController.java | Dos endpoints con su Swagger |
| Modificar | B/pedidos/domain/LineaPedido.java | `getProductoId` |
| Modificar | B/carrito/service/CarritoService.java | `reemplazar` |
| Modificar | B/carrito/domain/Carrito.java | `reemplazar` las líneas y quitar el cupón |
| Crear | F/features/pedidos/MisPedidosPage.tsx | Lista con grupos, acciones y páginas |
| Crear | F/features/pedidos/RepetirPedido.tsx | Selector de dirección, botón y confirmación |
| Crear | F/features/pedidos/historialApi.ts | Listar y repetir, con validación de la respuesta |
| Modificar | F/features/pedidos/ComprobantePage.tsx | Enlace a "Mis pedidos" y botón de repetir |
| Modificar | F/features/pedidos/pedidos.css | Estilos de la lista, con las variables existentes |
| Modificar | F/features/carrito/CarritoPage.tsx | Aviso de faltantes y cambios de precio |
| Modificar | F/App.tsx | Ruta `/cliente/pedidos` |
| Modificar | F/compartido/Layout.tsx | "Mis pedidos" en el menú del cliente |

## Diseño

**Lista** `GET /api/cliente/pedidos?pagina=1`
- 10 por página. La base ordena: primero en curso, después entregados y cancelados; dentro de cada grupo, por fecha de creación descendente y luego por id.
- `pagina` menor que 1 o no numérica: 400. Mayor que la última: lista vacía.
- La pantalla guarda la página en `?pagina=`, corrige los valores inválidos a 1 y pone el encabezado de cada grupo presente en la página.
- Se actualiza cada 10 segundos mientras la página tenga pedidos en curso, con `useDatos`.

**Detalle:** se reutiliza `ComprobantePage`, que ya muestra lo guardado, la cancelación, el reembolso y el seguimiento. "Ver seguimiento" lleva ahí; "Continuar al pago", a `/cliente/pedidos/{id}/pago`.

**Repetir** `POST /api/cliente/pedidos/{id}/repeticiones`
1. `RepeticionService`: pedido propio (404) y entregado o cancelado (409). Sin transacción propia, como `CompraService`.
2. `CarritoService.reemplazar`, en este orden, sin cambiar nada si algo falla:
   - restaurante suspendido: 409;
   - se separan los productos eliminados o agotados; si no queda ninguno: 409 con sus nombres;
   - mapa confirma sin cobertura: 409;
   - carrito con productos y `reemplazar=false`: 409 en el campo `reemplazar`. La pantalla pide confirmación y reintenta;
   - reemplaza las líneas a precio actual, sin cupón, en un solo guardado.
3. Responde 200 con `noAgregados` y `cambiosPrecio`; la pantalla recarga el carrito y navega a `/cliente/carrito` con esos avisos.

Las líneas que coinciden en producto y nota se actualizan en lugar de borrarse y crearse, para no chocar con la restricción única de `lineas_carrito`.

## Verificación por criterio
Sin pruebas automatizadas (CLAUDE.md). Se corre build, lint y tipos, y con la aplicación arriba y los usuarios de ejemplo:

| Historia | Cómo se verifica |
|---|---|
| HU-01 | API con `cliente1` y `cliente2`: orden, páginas, páginas inválidas, privacidad, otros roles. Pantalla: grupos, acciones, vacío, error, actualización, 360 px y ancho intermedio del menú |
| HU-02 | API y pantalla: detalle tras cambiar el menú, cancelado con reembolso, 404 ajeno |
| HU-03 | API: cada rechazo y el carrito sin cambios; agotado, eliminado, precio nuevo, confirmación, restaurante suspendido y cerrado, ajeno. Pantalla: flujo y avisos |

Para verificar se crean pedidos y se cambian menú y carritos de ejemplo en la base compartida; se restaura lo que se pueda (los pedidos quedan). Aviso antes de empezar.

## Dependencias nuevas
Ninguna. Sin migraciones.

## Riesgos y preguntas abiertas
- Si hay un pedido sin pagar y se repite otro, "Continuar al pago" del primero encontrará un carrito distinto: al pagar, la API no cobra y la pantalla lleva al resumen. Es el comportamiento actual y no se cambia.
- "Sin cobertura confirmada" se entiende como: el mapa confirmó que no hay. Si el mapa no responde, se permite repetir, como al agregar. Si querías bloquear también ese caso, dilo.
- Los 10 segundos de actualización no reordenan pedidos entre páginas hasta la siguiente consulta.
