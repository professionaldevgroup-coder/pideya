# Implementación: Costos y cupones

## Historias
HU-01 a HU-04 implementadas.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

- **API** (backend en el 8081, PostgreSQL local, mapas simulados): 126 comprobaciones pasan. Además, seis creaciones simultáneas del mismo código, con distintas mayúsculas y espacios, dejaron un solo cupón y cinco respuestas 409.
- **Pantallas** (Chrome sin ventana, 1280 y 360 px): 41 comprobaciones pasan. "Sin direcciones", "sin cupones" y el error del servidor se vieron con respuestas interceptadas en el navegador.

**No verificado:**
- El instante exacto de inicio y de fin. Se probó antes, durante y después con una ventana de 4 segundos; la comparación está en `Cupon.estado`.
- El openrouteservice real.
- El índice único por separado del servicio: el código siempre llega en mayúsculas, así que no se intentó insertar "pideya10" directamente en la base.

## Precisiones de la aprobación
- `carrito` usa `tarifas`; ninguna clase de `tarifas` importa `carrito`.
- El código es único por el índice `cupones_codigo_unico` sobre `upper(codigo)`.

## Desviaciones del plan
- **La V6 se aplicó antes de la revisión final.** El backend del 8080 (proceso 7380) seguía corriendo. Al compilar, DevTools lo reinició y ese reinicio aplicó la V6. La revisión posterior no encontró cambios por hacer: el archivo es el mismo que se aplicó.
- Los datos de ejemplo de cupones se aplicaron dos veces, porque el archivo cambió después de ese reinicio. El resultado es el esperado, sin duplicados.
- Archivos que no estaban en el plan: `features/tarifas/nombresCupon.ts` y `features/tarifas/cupones.css`. También cambió `carritoApi.ts`, para compartir la lectura del carrito.

## Datos: qué quedó distinto
- **`PRUEBA1`:** cupón de la verificación, desactivado y sin usos. No se puede eliminar desde la aplicación.
- Ocho cupones de ejemplo y tres usos: dos de `YAUSADO` y uno de `AGOTADO`.
- Lo demás se comparó antes y después, y quedó igual: carritos y direcciones de los dos clientes, datos, horario y menú de `restaurante1`, y tarifas. Los productos y direcciones temporales se eliminaron. Solo avanzaron los números de id.

## Pendientes
- El valor del cupón se valida después de los demás campos: si varios están mal, su error aparece en el segundo intento.
- Pedidos y pagos deben registrar el uso de forma atómica y devolverlo al cancelar.
