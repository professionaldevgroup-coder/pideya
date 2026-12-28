# Plan: Notificaciones dentro de la aplicación

## Archivos
Backend: rutas desde `backend/src/main/java/com/juanfedevmaster/app/pideya/`.

| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V11__crear_notificaciones.sql` | Tabla `notificaciones`, sin datos retroactivos |
| Crear | `notificaciones/domain/Notificacion.java` | Entidad |
| Crear | `notificaciones/repository/NotificacionRepository.java` | Paginar, contar no leídas, marcar |
| Crear | `notificaciones/service/NotificacionService.java` | Registrar, listar, contar, marcar una y todas; solo las propias |
| Crear | `notificaciones/dto/NotificacionResponse.java`, `NotificacionesResponse.java`, `NoLeidasResponse.java` | Salidas |
| Crear | `notificaciones/controller/NotificacionController.java` | Endpoints con Swagger |
| Crear | `pedidos/service/AvisoPedidoService.java` | Quién recibe aviso de cada cambio y con qué texto |
| Modificar | `pedidos/service/PedidoService.java` | Avisar al pagar |
| Modificar | `pedidos/service/PedidoRestauranteService.java` | Avisar al aceptar, preparar y despachar |
| Modificar | `pedidos/service/CancelacionService.java` | Avisar toda cancelación, antes de pedir el reembolso |
| Modificar | `pedidos/service/RecorridoService.java` | Avisar la entrega |
| Modificar | `restaurantes/service/RestauranteService.java` | Consultar el usuario dueño de un restaurante |
| Crear | `acceso/controller/ActividadSesionFilter.java` | El contador no alarga la sesión |
| Modificar | `compartido/config/SeguridadConfig.java` | `/api/notificaciones/**` para cliente y restaurante; registrar el filtro |

Frontend: rutas desde `frontend/src/`.

| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `features/notificaciones/notificacionesApi.ts` | Llamadas y tipos |
| Crear | `features/notificaciones/NotificacionesProvider.tsx`, `notificacionesContext.ts` | Contador cada 10 s, compartido entre menú y lista |
| Crear | `features/notificaciones/BotonNotificaciones.tsx` | Campana con contador, fuera del menú recogido |
| Crear | `features/notificaciones/NotificacionesPage.tsx`, `notificaciones.css` | Lista, páginas, abrir y marcar todas |
| Crear | `features/pedidos/PedidoRestaurantePage.tsx` | Un pedido del restaurante, destino del aviso |
| Modificar | `features/pedidos/pedidosRestauranteApi.ts` | Consultar un pedido (el endpoint ya existe) |
| Modificar | `compartido/Layout.tsx`, `Layout.css` | Campana y provider para cliente y restaurante |
| Modificar | `App.tsx` | `/cliente/notificaciones`, `/restaurante/notificaciones`, `/restaurante/pedidos/:id` |

## Diseño
**Creación.** Cada servicio que cambia el estado llama a `AvisoPedidoService.avisar(pedido)` dentro de su transacción. `NotificacionService.registrar` usa `Propagation.MANDATORY`: sin transacción abierta falla.

| Cambio | Cliente | Restaurante |
|---|---|---|
| Pagado | sí | sí (pedido nuevo) |
| Aceptado, en preparación, en camino, entregado | sí | no |
| Cancelado sin pagar | sí | no |
| Cancelado pagado, por el cliente o por tiempo | sí | sí |
| Cancelado por rechazo del restaurante | sí | no |

**Tabla.** `id, usuario_id, pedido_id, estado, mensaje, creada_en, leida`, con `UNIQUE (usuario_id, pedido_id, estado)`: un aviso por cambio y destinatario. El texto lo arma el backend al crear el aviso e incluye número, restaurante y qué pasó (y total o motivo cuando aplica).

**API** (común a dos roles, sin prefijo):

| Método y ruta | Respuesta |
|---|---|
| `GET /api/notificaciones?pagina=1` | 10 por página, más recientes primero |
| `GET /api/notificaciones/no-leidas` | `{cantidad}` |
| `POST /api/notificaciones/{id}/lecturas` | 204; 404 si es de otro usuario |
| `POST /api/notificaciones/lecturas` | 204, marca todas |

El administrador recibe 403 en las cuatro.

**Sesión.** Hoy cualquier petición renueva la sesión, así que un contador cada 10 s la haría eterna. `ActividadSesionFilter` guarda en la sesión la hora de la última actividad con el `Clock`; todas las peticiones la renuevan menos `GET /api/notificaciones/no-leidas`. Si pasó `SESION_EXPIRACION`, invalida la sesión y se responde 401 "sesión expirada".

**Frontend.** El provider usa `useDatos` cada 10 s, en pausa con la pestaña oculta. Ante un 401 la sesión se da por terminada, se desmonta y deja de consultar (lleva al inicio de sesión). Otros errores no se muestran: se conserva el último número. La lista no consulta por su cuenta: se recarga cuando cambia el contador, para no alargar la sesión. Abrir un aviso lo marca y navega al pedido.

## Verificación por criterio
Sin pruebas automatizadas (CLAUDE.md). Build del backend, lint y build del frontend, y con la aplicación corriendo:

| Historia | Cómo se verifica |
|---|---|
| HU-01 | Recorrer un pedido por todos los estados y las tres cancelaciones; pago rechazado y acción repetida sin aviso |
| HU-02 | Pago, cancelación del cliente, vencimiento y rechazo; `restaurante2` no ve avisos de `restaurante1` |
| HU-03 | Contador en escritorio y 360 px; "99+" y cero; expiración con `SESION_EXPIRACION` corta; 403 del administrador, 401 sin sesión |
| HU-04 | Paginación, marcar una y todas, 404 con aviso ajeno, navegación al pedido, vacío y error |

"Todo o nada" y "Pedidos anteriores" se revisan en parte: un cambio rechazado no deja aviso, y la migración no inserta filas. Forzar un fallo a mitad de la transacción queda sin verificar con la aplicación; se revisa en el código.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- La verificación usa la base `pideya` y los usuarios de ejemplo: crea pedidos y avisos, y cambia estados. **Avísame si estás probando algo ahí.**
- La migración V11 se crea solo con el puerto 8080 libre.
- Cuando llega un aviso con la lista abierta, la recarga cuenta como actividad una vez.
- Si el aviso falla al pagar, se deshace todo el pago en la base, igual que hoy con el cupón; la pasarela es simulada.
