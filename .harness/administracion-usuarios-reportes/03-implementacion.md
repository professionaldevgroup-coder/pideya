# Implementación: Administración de usuarios y reportes

Historias HU-01 a HU-04 implementadas. Build del backend y lint, tipos y build del frontend pasan. Sin pruebas automatizadas (CLAUDE.md).

## Verificado con la aplicación corriendo
- HU-01: páginas de 10, búsqueda sin tildes ni mayúsculas, filtros, sin resultados, sin hash, 401 y 403.
- HU-02: dos sesiones y un seguimiento activo, mensajes de inicio de sesión, restablecimiento, pedidos en curso, desbloqueo, administrador por API, repetición e inexistente.
- HU-03: 409 en cada estado y con dos pedidos, en camino, catálogo, pago rechazado sin cobro y estado conservado.
- Candados: otro pago al mismo restaurante sin demora con la pasarela sin respuesta; el bloqueo espera ese cobro; 30 carreras de pago y bloqueo; 8 rondas con cupón compartido, sin errores 500 ni interbloqueos en el log.
- HU-04: cifras contra los pedidos creados, totales, rango por defecto, sin datos, rangos inválidos.
- Pantallas a 1280 y 360 px: sin desplazamiento horizontal; bloquear, desbloquear y error de rango.

## No verificado
- El instante exacto de medianoche: no se puede cambiar el reloj. Sí se comprobó que un pago de las 19:24 de Bogotá, ya del día siguiente en UTC, cuenta en el día de Bogotá.

## Desviaciones del plan
- El reporte es una consulta agregada en `administracion/repository/ReporteRepository` (precisión 4). No se tocaron pagos ni `PedidoPagadoDto`. Excepción de capas documentada en CLAUDE.md.
- La búsqueda traduce también mayúsculas y Ñ: `lower()` en esta base no convierte letras con tilde. Se detectó al verificar.

## Datos que quedaron en la base pideya
Usuarios `verif-adm-*`, restaurantes `Verif Bloqueo *` (suspendidos), sus pedidos y dos cupones `VERIF*`/`VERIG*` desactivados. Ninguna cuenta quedó bloqueada.

## Observaciones ajenas a este cambio
- `docker-compose.yml` está versionado, aunque CLAUDE.md dice que no se cree. No se tocó.
