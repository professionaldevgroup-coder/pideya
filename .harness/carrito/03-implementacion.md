# Implementación: Carrito

## Historias
HU-01 a HU-05 implementadas y verificadas con la aplicación corriendo.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

- **API** (backend en el 8081, PostgreSQL local, mapas simulados): 71 comprobaciones pasan.
- **Pantallas** (Chrome sin ventana, ancho de 420 px): 22 comprobaciones pasan.

**No verificado:** ancho de escritorio, el menú de un cliente sin direcciones, dos peticiones simultáneas y el openrouteservice real.

## Desviaciones del plan
- Se agregó `carrito/dto/AceptacionPrecioRequest.java` para el botón "Entendido".
- `Producto` ganó `getRestauranteId()`.
- La columna del precio se llama `precio_referencia`.
- Volver a agregar un producto no cambia su precio de referencia: solo "Entendido".

## Datos y entorno
- La migración V5 quedó aplicada en la base local.
- Los productos, direcciones y cambios temporales de la verificación se revirtieron; los carritos de `cliente1` y `cliente2` quedaron vacíos.
- El backend en el 8080 y el frontend en el 5173 que ya estaban corriendo no se detuvieron.
