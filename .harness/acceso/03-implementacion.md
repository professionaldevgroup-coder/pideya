# Implementación: Acceso

## Historias
HU-01 a HU-05 implementadas.

## Verificación
Hecha con la aplicación corriendo, sobre un PostgreSQL 18 temporal en Docker. No se escribieron pruebas, por la regla de CLAUDE.md.

| Historia | Resultado |
|---|---|
| HU-01 | Registro, duplicados con mayúsculas y minúsculas, datos inválidos, límites de 8 y 72 caracteres, rol ignorado y seis registros simultáneos con el mismo correo: solo uno se crea |
| HU-02 | Inicio por rol, credenciales incorrectas con el mismo mensaje, campos vacíos, recarga y redirección con sesión |
| HU-03 | Cierre, volver atrás, cookie anterior rechazada y expiración con `SESION_EXPIRACION=1m`. El valor de 2 horas no se esperó en tiempo real |
| HU-04 | Vistas propias y ajenas de los tres roles; tres roles por tres prefijos en la API; visitante y rutas no declaradas |
| HU-05 | Base vacía sin perfil, con `local`, reinicio con `local` y arranque posterior sin él. Solo hay hashes en la tabla y en `backend/src` |

El build del backend y el lint, los tipos y el build del frontend pasan.

## Problemas encontrados y corregidos al verificar
- Con la base de datos caída, iniciar sesión respondía 200 sin contenido. Ahora responde 503.
- Un registro duplicado simultáneo escribía el correo en los logs. Se desactivó el detalle de errores de PostgreSQL.

## Desviaciones del plan
- `frontend/src/main.tsx` no cambió: el proveedor de sesión quedó en `App.tsx`, para que `/salud` funcione sin consultar la sesión.
- Se agregó `rutasPorRol.ts`.
- Se quitó la exclusión de `UserDetailsServiceAutoConfiguration`, que ya no hace falta.
- Se quitó `db/migration/.gitkeep`, porque la carpeta ya tiene una migración.

## Pendientes
- La validación de propietario en el servicio queda como convención en CLAUDE.md. Se aplicará cuando existan recursos con dueño, como los pedidos.
- La página avisa que la sesión expiró al recargar o al cerrar sesión. Las funcionalidades que consulten datos deben tratar igual el 401.
- Recuperación de contraseña, perfil y bloqueo por intentos fallidos: fuera de alcance.

## Ajuste a la arquitectura por capas
Después de la implementación, el backend se reorganizó según CLAUDE.md. Las rutas de `02-plan.md` corresponden a la organización anterior.

- `acceso` quedó dividido en `controller`, `dto`, `service`, `domain` y `repository`. `configuracion` y `salud` pasaron a `compartido` (`config`, `error` y `salud`).
- `SesionService` ya no conoce HTTP: solo valida las credenciales. La sesión y su cookie las maneja `SesionHttp`, en `controller`.
- `UsuarioService` devuelve un DTO en lugar de la entidad.
- `CorreoRegistradoException` se reemplazó por `ConflictoException`, en `compartido`, para que el manejo de errores no dependa de un módulo.
- La API y las migraciones no cambiaron.

Se verificó otra vez por API y en Chrome, ahora sobre el PostgreSQL local. No se repitieron la expiración, el registro simultáneo ni la base de datos caída.

### Fallo corregido en esta etapa
Después de cerrar sesión, el botón "Atrás" podía mostrar la página anterior con el nombre del usuario, porque el navegador la restauraba desde su caché. La API sí rechazaba las peticiones. Ahora `SesionProvider` recarga la página cuando se restaura, y lleva al inicio de sesión. La primera verificación no lo detectó.
