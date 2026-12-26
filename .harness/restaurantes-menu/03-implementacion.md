# Implementación: Restaurantes y menú

## Historias
HU-01 a HU-08 implementadas. La interfaz no se verificó en un navegador.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

Por API, con la aplicación corriendo en el puerto 8081, sobre el PostgreSQL local y con la JVM en `Asia/Tokyo`: 110 comprobaciones pasan.

| Historia | Verificado | Falta revisar en el navegador |
|---|---|---|
| HU-01 | Registro, inicio de sesión de la cuenta creada, campos inválidos, repetidos, nada creado al fallar, otros roles y visitante | Formulario, mapa y mensajes por campo |
| HU-02 | Lista, edición, edición inválida, nombre ajeno, punto conservado, 404 | Lista, íconos y lista vacía (no se vació la base) |
| HU-03 | Faltantes juntos y por separado, activar, suspender, aviso, editar suspendido, activo sin productos o sin horario | Botones y avisos |
| HU-04 | Altas, límites de 60 caracteres, repetidas, borrar vacía, 409 con productos, acceso cruzado 404 | Formularios |
| HU-05 | Altas, edición, límites, repetidos, bajas, acceso cruzado 404 y menú ajeno intacto | Formularios y confirmación al eliminar |
| HU-06 | Agotar, persistir y reactivar | Botón |
| HU-07 | Guardar, inválidos, apertura incluida y cierre excluido alrededor de la hora actual, franja de ayer, hora de Bogotá | Controles de hora |
| HU-08 | Datos por API, tipos distintos, horario nocturno, reinicios sin duplicar, arranque sin perfil `local` | Vista de cada restaurante |

Sin el perfil `local` se comprobó que la aplicación arranca sobre la base ya poblada. Que los datos de ejemplo no se carguen en una base vacía se sigue de las ubicaciones de Flyway y no se probó.

## Desfase de horas (ajuste 3)
Ocurrió. Con `hibernate.jdbc.time_zone=UTC`, un horario de 11:00 a 22:00 se leía como 06:00 a 17:00 en Bogotá y como 20:00 a 07:00 en Tokio. Se corrigió con `@JdbcTypeCode(SqlTypes.LOCAL_TIME)` en `Franja`, sin cambiar la propiedad. Después, lectura y escritura coinciden con la base en ambas zonas. La comprobación usó una clase temporal que revertía su transacción y ya se borró.

## Límites de horario (script de `jshell`, ya borrado)
19 casos sobre la clase compilada, todos correctos. 2026-12-28 es lunes.

| Horario | Momento | Resultado |
|---|---|---|
| Lunes 08:00-20:00 | lunes 07:59 / 08:00 / 19:59 / 20:00 | cerrado / abierto / abierto / cerrado |
| Lunes 08:00-20:00 | martes 08:00 | cerrado |
| Lunes 18:00-02:00 | lunes 01:00 / 17:59 / 18:00 / 23:59 | cerrado / cerrado / abierto / abierto |
| Lunes 18:00-02:00 | martes 00:00 / 01:59 / 02:00 / 18:00 | abierto / abierto / cerrado / cerrado |
| Domingo 18:00-02:00 | domingo 18:00, lunes 01:00 / 02:00 | abierto, abierto / cerrado |
| Lunes 18:00-00:00 | lunes 23:59, martes 00:00 | abierto, cerrado |
| Sin horario | lunes 12:00 | cerrado |

## Desviaciones del plan
- El registro envía `{datos, cuenta}`, así que los errores llegan como `datos.campo` y `cuenta.campo`.
- Se agregaron `useDatos.ts` y `formatos.ts` en `features/restaurantes`.
- `categoria-saludable.png` se redujo de 1024 a 512 px. El original sigue en `docs/images/`.

## Notas
- La verificación dejó en la base un restaurante `Verif …` suspendido, con su cuenta `verif-rest-…@ejemplo.com`. No hay borrado de restaurantes.
- El backend (8080) y el frontend (5173) que ya estaban levantados siguen corriendo. El 8080 se recargó solo con DevTools y aplicó V3. Los que se levantaron en el 8081 se detuvieron.
- `docker-compose.yml` existe en la raíz aunque CLAUDE.md pide no crearlo. No se tocó.
