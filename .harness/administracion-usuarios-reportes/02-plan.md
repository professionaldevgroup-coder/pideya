# Plan: Administración de usuarios y reportes

Rutas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V13__bloquear_usuarios.sql` | `usuarios.bloqueado BOOLEAN NOT NULL DEFAULT FALSE` |
| Modificar | `B/acceso/domain/Usuario.java` | `bloquear()` (sube la versión de sesión) y `desbloquear()` |
| Modificar | `B/acceso/repository/UsuarioRepository.java` | Búsqueda paginada y consultas con bloqueo de fila |
| Modificar | `B/acceso/service/UsuarioService.java`, `UsuarioAutenticado.java` | Buscar, bloquear, desbloquear, ids bloqueados |
| Modificar | `B/acceso/service/SesionService.java` | Rechazar la cuenta bloqueada después de validar la contraseña |
| Modificar | `B/acceso/controller/SesionController.java` | Documentar el 403 de cuenta bloqueada |
| Crear | `B/acceso/dto/CuentaDto.java` | id, nombre, correo, rol, bloqueado (sin hash) |
| Crear | `B/compartido/error/CuentaBloqueadaException.java` | 403 |
| Modificar | `B/compartido/error/ErroresHandler.java` | Manejar esa excepción |
| Modificar | `B/restaurantes/service/RestauranteService.java` | Ocultar bloqueados, `activo` falso en carrito, exigir que reciba pedidos |
| Modificar | `B/pedidos/service/PedidoService.java`, `B/pedidos/repository/PedidoRepository.java` | Verificar al cobrar, contar por atender, consulta de pagados en un rango |
| Modificar | `B/pagos/service/PagoService.java`, `B/pagos/repository/ReembolsoRepository.java` | Reembolsos de varios pedidos |
| Modificar | `B/seguimiento/controller/ConexionesSeguimiento.java`, `SeguimientoController.java` | Cerrar el seguimiento de una sesión que ya no vale |
| Crear | `B/pedidos/dto/PedidoPagadoDto.java` | Fila para los reportes |
| Crear | `B/administracion/controller/UsuarioAdministracionController.java`, `ReporteController.java` | Endpoints |
| Crear | `B/administracion/service/UsuarioAdministracionService.java`, `ReporteService.java` | Regla de bloqueo y sumas |
| Crear | `B/administracion/dto/UsuariosResponse.java`, `EstadoUsuarioRequest.java`, `ReporteResponse.java` | Entradas y salidas |
| Crear | `F/features/administracion/UsuariosPage.tsx`, `usuariosApi.ts`, `ReportesPage.tsx`, `reportesApi.ts`, `administracion.css` | Dos pantallas |
| Modificar | `F/App.tsx`, `F/compartido/Layout.tsx` | Rutas y enlaces Usuarios y Reportes |

## Diseño

**Endpoints** (solo administrador; ya cubiertos por `/api/administracion/**`)
- `GET /api/administracion/usuarios?texto&rol&bloqueado&pagina`
- `PUT /api/administracion/usuarios/{id}/estado` con `{ "bloqueado": true }`
- `GET /api/administracion/reportes?desde&hasta&restauranteId`

**Sesiones.** Bloquear sube `versionContrasena`; `SesionVigenteFilter`, que ya existe, cierra todas las sesiones en la petición siguiente. Desbloquear no la baja. El seguimiento guarda la sesión de cada conexión y comprueba `sigueVigente` antes de cada envío. La pantalla llega al inicio de sesión con la consulta del contador de avisos (10 s).

**Inicio de sesión.** La comprobación de bloqueo va después de `authenticate`, así la contraseña incorrecta da el error de siempre.

**Bloquear un restaurante**, en una transacción:
1. Bloquea la fila del usuario del restaurante (`FOR UPDATE`).
2. Cuenta sus pedidos PAGADO, ACEPTADO y EN_PREPARACION. Si hay, 409.
3. Marca la cuenta.

**Pagar**, en la transacción de cobro y antes de llamar a la pasarela: toma la misma fila con `FOR SHARE`; si está bloqueada, 409 sin cobrar. Los pagos entre sí no se esperan; pago y bloqueo sí, y por eso solo uno se aplica.

**Restaurante bloqueado.** Su `estado` (activo o suspendido) no se toca: el bloqueo solo se lee de la cuenta. Por eso al desbloquear queda como estaba. Catálogo, cobertura, comentarios y carrito lo tratan como no disponible.

**Lista de usuarios.** Paginada en la base, 10 por página. Sin tildes con `translate()` de PostgreSQL sobre nombre y correo, sin extensión nueva. La `ñ` se conserva.

**Reportes.** Una consulta trae los pedidos pagados en el rango (inicio del día `desde` hasta antes del día siguiente a `hasta`, en Bogotá). `ReporteService` suma por restaurante y calcula los totales a partir de esas filas. Sin fechas usa los últimos 30 días con el `Clock` inyectado, y la respuesta devuelve el rango usado. El reembolso se lee de `reembolsos`.

## Verificación por criterio
Sin pruebas automatizadas (CLAUDE.md). Build del backend; lint, tipos y build del frontend; y con la aplicación corriendo y los usuarios de ejemplo:

| Historia | Cómo |
|---|---|
| HU-01 | API y pantalla: paginación, tildes, filtros, sin hash, 401 y 403 |
| HU-02 | Dos sesiones y un seguimiento abierto; bloquear, iniciar sesión, restablecer contraseña, desbloquear |
| HU-03 | Pedido en cada estado; catálogo, carrito y pago; pago y bloqueo lanzados a la vez, varias veces |
| HU-04 | Comparar cifras con los pedidos creados en la verificación; rango inválido y vacío |

La verificación deja usuarios y pedidos en la base local compartida. Aviso antes de empezarla y dejo desbloqueadas las cuentas al terminar. El límite de medianoche no se puede provocar sin cambiar el reloj: se revisa en el código y queda reportado como no verificado.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- **Desglose por día:** las historias que aprobaste decían filas por fecha y restaurante; tu punto 9 dice filas por restaurante. El plan hace una fila por restaurante, con el rango como filtro de fecha.
- El selector "un restaurante" del reporte se mantiene de las historias.
- La migración V13 solo se crea con el puerto 8080 libre.
- Los reportes suman en memoria: suficiente para este volumen.
