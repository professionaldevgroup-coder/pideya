# Implementación: Catálogo del cliente

## Historias
HU-01 a HU-03 implementadas y verificadas con la aplicación corriendo.

## Peticiones a openrouteservice
Contadas con un servicio simulado.

| Consulta | Peticiones |
|---|---|
| Primera lista con una dirección nueva | 1, con todos los restaurantes cercanos |
| 5 listas repetidas y el menú de cada restaurante | 0 |
| Alternar entre dos direcciones ya consultadas | 0 |
| Servicio caído, con distancias guardadas | 0, y el catálogo se ve normal |
| Después de mover un solo restaurante | 1, solo con ese |
| Dirección a la que ninguno puede llegar por línea recta | 0 |

No se probó contra el openrouteservice real. El adaptador no cambió.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

- **API** (backend en el 8081, PostgreSQL local): 41 comprobaciones pasan. Lista, orden, datos, horario (apertura incluida, cierre excluido, sin horario, pasada la medianoche), menú, agotados, categorías y menú vacíos, sin cobertura, sin ruta, fallo total y parcial de mapas, suspendido, inexistente, dirección ajena, otros roles, visitante y Swagger.
- **Pantallas** (Chrome sin ventana, ancho de 420 px): 19 comprobaciones pasan. Sin direcciones y su botón, menú sin dirección, dirección principal y cambio, búsqueda y filtro, los tres mensajes, reintentar, cerrado, agotado, 404 en pantalla y "Mis direcciones" sin "Ver cobertura".

**No verificado:** pantallas en ancho de escritorio, el mensaje de menú vacío y el de "no se pudo verificar" dentro del menú (ambos comprobados solo por API).

## Desviaciones del plan
- Se agregaron `FichaRestaurante.tsx` (compartida por lista y menú) y `BotonPrimeraDireccion.tsx`.
- `formatos.ts` y `restaurantesApi.ts` cambiaron para compartir `enKilometros` y `leerCategoria`.

## Datos que quedaron en la base
No hay borrado de cuentas ni de restaurantes. Quedaron, de dos ejecuciones de la verificación:
- Restaurantes `Arepas María Verif 322693` y `Arepas María Verif 322706`, suspendidos, con sus cuentas `verif-rc-…@ejemplo.com`.
- Clientes `verif-cat-322693@ejemplo.com` y `verif-cat-322706@ejemplo.com`, sin direcciones.

Las direcciones temporales se eliminaron. Los restaurantes de ejemplo no se modificaron.
