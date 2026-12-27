# Plan: Costos y cupones

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `R/` = `backend/src/main/resources/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | R/db/migration/V6__crear_cupones.sql | Tablas `cupones` y `usos_cupon`, y columna `carritos.cupon_id` |
| Crear | R/db/datos-ejemplo/R__usuarios_ejemplo_cupones.sql | Cupones de ejemplo: uno por tipo, uno por estado y uno ya usado por `cliente1` |
| Modificar | R/application.properties | Tiempo de preparación y velocidad de la moto |
| Modificar | .env.example, README.md | Documentar las dos variables y el valor inicial de preparación |
| Crear | B/tarifas/domain/Cupon.java, TipoCupon.java, EstadoCupon.java, UsoCupon.java | Cupón, estado según la hora y usos |
| Crear | B/tarifas/repository/CuponRepository.java, UsoCuponRepository.java | Acceso a datos |
| Crear | B/tarifas/service/DescuentoCupon.java | Interfaz: calcula el descuento de un tipo |
| Crear | B/tarifas/service/DescuentoPorcentaje.java, DescuentoValorFijo.java, DescuentoEnvioGratis.java | Una implementación por tipo |
| Crear | B/tarifas/service/CuponService.java | Gestión, motivos de rechazo y descuento |
| Crear | B/tarifas/service/TiempoEntregaService.java | Minutos estimados; solo calcula |
| Crear | B/tarifas/controller/AdministracionCuponController.java | Endpoints del administrador |
| Crear | B/tarifas/dto/CuponRequest.java, CuponResponse.java, EstadoCuponRequest.java, CuponAplicadoDto.java | Entradas y salidas |
| Modificar | B/carrito/domain/Carrito.java | `cuponId`: aplicar y quitar; se pierde al vaciar o cambiar de restaurante |
| Modificar | B/carrito/service/CarritoService.java | Compartir con el resumen el armado de la respuesta y la consulta de cobertura |
| Crear | B/carrito/service/ResumenService.java | Arma el resumen, aplica y quita el cupón |
| Crear | B/carrito/controller/ResumenController.java | Endpoints del resumen y del cupón |
| Crear | B/carrito/dto/ResumenResponse.java, AplicarCuponRequest.java | Salida y entrada |
| Crear | F/features/tarifas/cuponesApi.ts, CuponesPage.tsx, FormularioCupon.tsx | Pantalla del administrador |
| Crear | F/features/carrito/resumenApi.ts, ResumenPage.tsx, CuponResumen.tsx | Pantalla del resumen |
| Modificar | F/features/carrito/ResumenCarrito.tsx, BarraCarrito.tsx, carrito.css | Enlace "Ver resumen" con la dirección elegida, y estilos |
| Modificar | F/features/acceso/CampoTexto.tsx | Admitir `datetime-local` |
| Modificar | F/compartido/Layout.tsx | Enlace "Cupones"; conservar la dirección al ir al carrito; el selector de dirección actualiza el resumen |
| Modificar | F/App.tsx | Rutas `/cliente/resumen` y `/administracion/cupones` |

## Diseño

### Datos
- `cupones`: `codigo` único y guardado en mayúsculas, `tipo`, `valor` (nulo en envío gratis), `compra_minima`, `inicio` y `fin` (`TIMESTAMPTZ`), `limite_usos`, `activo`. Restricciones `CHECK` para los rangos y para `fin > inicio`.
- `usos_cupon`: cupón y usuario, únicos. Esta funcionalidad solo la lee; pedidos y pagos escribirán en ella. Los usos se cuentan desde aquí, sin un contador aparte.
- `carritos.cupon_id` es opcional: el cupón aplicado vive y muere con el carrito.

### API
| Método y ruta | Cuerpo | Respuestas |
|---|---|---|
| GET `/api/administracion/cupones` | | 200 |
| POST `/api/administracion/cupones` | cupón | 201, 400, 409 |
| PUT `/api/administracion/cupones/{id}` | cupón | 200, 400, 404, 409 |
| PUT `/api/administracion/cupones/{id}/estado` | activo | 200, 400, 404 |
| GET `/api/cliente/carritos/actual/resumen?direccionId=` | | 200, 400, 404 |
| PUT `/api/cliente/carritos/actual/cupon` | codigo | 204, 400, 409 |
| DELETE `/api/cliente/carritos/actual/cupon` | | 204 |

Todas devuelven además 401 y 403. No hay DELETE de cupones: se desactivan.

### Cupones
- **Interfaz `DescuentoCupon`:** la justifican tres implementaciones reales, una por tipo. `CuponService` elige por `TipoCupon`.
  - Porcentaje: `subtotal × valor / 100`, redondeado al peso con `HALF_UP`.
  - Valor fijo: el menor entre valor y subtotal.
  - Envío gratis: el envío. Si no hay costo de envío, no hay descuento todavía.
- **Código:** se le quitan los espacios de los extremos y pasa a mayúsculas, al guardar y al aplicar.
- **Fechas:** la API recibe y devuelve fecha y hora de Bogotá; el backend convierte a `Instant` y usa el `Clock` inyectado. Vigente si `inicio <= ahora < fin`.
- **Motivos, en este orden:** inexistente, inactivo, aún no empieza, vencido, ya usado, agotado, compra mínima.
- **Estado en la lista, en este orden:** inactivo, vencido, agotado, programado, vigente.
- **Edición (409):** código repetido, límite menor que los usos registrados, y cambio de código o tipo si ya tiene usos.
- **Rangos:** valor fijo de $1 a $1.000.000, compra mínima de $0 a $1.000.000, límite de 1 a 1.000.000 usos.

### Resumen
- La respuesta trae el carrito, la cobertura, `costoEnvio`, `descuento`, `total`, `minutosEstimados`, el cupón con su `motivoRechazo` y la lista de impedimentos.
- El subtotal es el del carrito, que ya excluye los productos agotados, eliminados o no disponibles. Con ese mismo valor se compara la compra mínima.
- `CoberturaService` entrega distancia y envío sin cambios. Sin `CON_COBERTURA`, envío, total y minutos llegan nulos.
- El cupón se valida en cada consulta. Si falla, el descuento es 0 y llega el motivo; el cupón sigue guardado y vuelve a descontar si cumple otra vez.
- Un cupón nuevo que se rechaza (409) no reemplaza al anterior. Con el carrito vacío no se puede aplicar (409).
- Minutos: `preparación + km × 60 / velocidad`, redondeado hacia arriba una sola vez, al final. Valores en `PREPARACION_ESTIMADA` (20m) y `MOTO_VELOCIDAD_KMH` (30).
- La consulta a mapas queda fuera de toda transacción, como hoy.

### Frontend
- El resumen lee la dirección de `?direccion=`, o usa la principal, y tiene su propio selector porque en celular la cabecera no lo muestra. Cambiarla consulta de nuevo.
- Mensajes distintos para "no entrega en esta dirección" y "no pudimos verificar la cobertura"; este último con "Reintentar".
- Carga, error y vacío en ambas pantallas. El frontend no calcula valores ni convierte fechas.
- Formulario de cupón centrado, de 480 px. El campo valor se oculta en envío gratis.
- Sin botón de pagar: esa función aún no existe.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo: otro backend en el 8081 y los mapas simulados con `ORS_URL`, para fijar las distancias.

| Historia | Cómo |
|---|---|
| HU-01 | API con rutas de 2, 2,1, 3, 3,1, 8 y 8,1 km, sin ruta y con mapas caídos; minutos exactos y con fracción; cambio de tarifas; dirección ajena; otros roles; impedimentos; pantalla en escritorio y 360 px |
| HU-02 | API: tres tipos, cada límite de los rangos, código repetido con mayúsculas y espacios, cinco estados, otros roles; pantalla con carga, vacío y errores |
| HU-03 | API: editar, límite menor que los usos, código y tipo con usos, desactivar y activar, inexistente |
| HU-04 | API: $1.498,50 y $1.499,40 dan $1.499; valor fijo mayor que el subtotal; envío gratis con y sin cobertura; cada motivo de rechazo; compra mínima exacta; producto agotado y eliminado; reemplazo rechazado; otra sesión; vaciar |

- El instante exacto de inicio y de fin no se puede fijar desde fuera: se verifica cruzando ambos límites con un cupón de pocos minutos, y revisando la comparación en el código.
- Además: build del backend; lint, tipos y build del frontend.
- Usa `cliente1`, `cliente2`, `restaurante1` y `admin` en la base local. Avisaré antes de empezar y restauraré los datos al terminar.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- Dos administradores que editan el mismo cupón a la vez: queda lo último guardado.
- Pedidos y pagos deberán validar otra vez el cupón y registrar el uso de forma atómica, para que solo un cliente obtenga el último.
- Sin preguntas abiertas.
