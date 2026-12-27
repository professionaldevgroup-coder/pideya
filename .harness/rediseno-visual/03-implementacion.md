# Implementación: Rediseño visual del frontend

## Historias
HU-01 a HU-04 implementadas. Solo cambió `frontend/`.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. Lint, tipos y build del frontend pasan.

127 comprobaciones en Chrome sin ventana pasan: sin desplazamiento horizontal a 360, 390, 768, 900, 901 y 1440 px (acceso solo a 360 y 1440 en la captura, medido en los seis anchos), catálogo, carrito lateral y barra, controles ocupados durante la petición, rechazos, menú con teclado y limpieza del carrito al cerrar sesión.

**No verificado:** cliente sin direcciones, cobertura sin verificar (openrouteservice caído), sesión expirada, lector de pantalla y navegadores distintos de Chrome.

## Desviaciones del plan
- La búsqueda se guarda en el contexto del cliente, no en `?q=`. Por eso se conserva al volver al catálogo.
- Archivos adicionales: `carrito/ResumenCarrito.tsx`, `BarraCarrito.tsx`, `useCambioLinea.ts` y `unidades.ts`.
- `salud/InicioPage.css` no cambió: ya usaba las variables.

## Diferencias con los mockups
- Sin "Mis pedidos"; se agregaron "Mis direcciones", "Cerrar sesión" y la categoría "Todos".
- Íconos de categoría de `assets/icons`, distintos a los dibujados en el mockup.
- Se conservan los textos actuales y la descripción del restaurante.

## Entorno
- Dependencias nuevas: `@fontsource-variable/figtree` y `@fontsource-variable/bricolage-grotesque`.
- Los productos temporales se eliminaron y el carrito de `cliente1` quedó vacío.
- El backend (8080) y el frontend (5173) que ya corrían no se detuvieron.

## Ajustes de formularios
Aplicados los 8 ajustes. Se creó la sección "Diseño visual" en CLAUDE.md, que no existía. Lint y build pasan; la verificación de formularios dio 64/64.

- "Agregar/Editar/Quitar nota" y "Eliminar" del carrito lateral siguen como enlaces, como en el mockup.
- El selector llega a 360 px a 1440 px de ancho; en pantallas menores se corta antes. El margen lateral del menú se redujo y ya no queda alineado con el contenido.
- Los fallos intermitentes coincidieron con el uso simultáneo de `cliente1`. Sin ese uso, dos corridas completas dieron 64/64 en formularios y 127/127 en la suite general.
