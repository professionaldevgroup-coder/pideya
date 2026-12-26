# Implementación: Direcciones, cobertura y tarifas de envío

## Historias
HU-01 a HU-06 implementadas. La interfaz no se verificó en un navegador.

## Peticiones a openrouteservice por consulta de cobertura
| Consulta | Peticiones |
|---|---|
| Primera vez, dos restaurantes | 1 |
| Repetida, sin cambiar ningún punto | 0 |
| Después de mover un solo restaurante | 1, solo con ese restaurante |
| Todos descartados por línea recta | 0 |

Se contaron con el servicio simulado. Con el servicio real no se pueden contar, pero la primera consulta tardó 403 ms y la repetida 11 ms.

## Verificación
No se escribieron pruebas, por la regla de CLAUDE.md. El build del backend y el lint, los tipos y el build del frontend pasan.

Se hizo por API, con la aplicación en el puerto 8081 y el PostgreSQL local.

**Con el servicio simulado:** 153 comprobaciones, 151 pasan. Las 2 que fallaron eran errores del script y no de la aplicación:
- Esperaba "Casa" como la dirección más antigua, pero en la base se había insertado de segunda. Se agregó un orden al archivo de datos de ejemplo.
- Comparaba 7.999,99 m con un número decimal impreciso. El estado, la distancia y el costo recibidos eran correctos.

| Historia | Verificado | Falta revisar en el navegador |
|---|---|---|
| HU-01 | Resultados, orden de coordenadas, límites del texto, sin resultados, siete tipos de fallo (espera de 5 s incluida), otros roles y visitante | Mapa, lista de resultados y mensajes |
| HU-02 | Alta, límites, coordenadas fuera de rango, sin punto y nombre repetido | Que no deje guardar sin confirmar el punto: es una regla de la pantalla |
| HU-03 | Orden, principal única, edición, borrado de la principal, acceso cruzado 404 y peticiones simultáneas | Lista, lista vacía y confirmación al eliminar |
| HU-04 | Valores iniciales, límites, cobertura menor que la base, otros roles y efecto inmediato | Formulario |
| HU-05 | Tabla de costos, 8.000 m y 8.000,01 m, distancias guardadas, mezcla de guardadas y fallo, cambio de puntos, suspendidos, sin activos y consultas simultáneas | Textos de cada resultado |
| HU-06 | Datos por API y reinicio sin duplicados | |

El margen de la línea recta se probó con 7.990, 8.050 y 8.699 m, que consultan la ruta, y con 8.701 m, que descarta sin consultar.

**Con openrouteservice real:** dos búsquedas y siete consultas de matriz, como máximo.

| Dirección | Arepas La Trasnochada | La Hamburguesería |
|---|---|---|
| Casa (cliente1) | 5,327 km, $7.000 | 3,059 km, $5.000 |
| Casa de los papás (cliente1) | Sin cobertura, por línea recta | Sin cobertura, por línea recta |
| Apartamento (cliente2) | 0,655 km, $3.000 | 7,614 km, $9.000 |
| Parque de Sabaneta (temporal) | Sin cobertura, 9,448 km de ruta | Sin cobertura, por línea recta |

La clave funciona en la cabecera, también para la búsqueda.

**No verificado:** "Sin ruta" con el servicio real. Se probaron cuatro puntos de montaña y todos tenían ruta. Solo se comprobó con el simulado, que responde `null` como describe el foro de openrouteservice.

## Desviaciones del plan
- `tarifas.id` es INTEGER y no SMALLINT, para no complicar la entidad.
- `leerLista` y los demás validadores del frontend salieron de `restaurantesApi.ts` a `api/lectura.ts`, como decía el plan, y se agregó `opcional`.

## Notas
- El backend del puerto 8080 seguía corriendo durante el trabajo (proceso 22168, iniciado a las 15:33). Se recargó solo y fue el que aplicó V4, apenas se guardó el archivo. La migración ya estaba completa, pero no alcanzó a revisarse en el archivo antes de aplicarse. No se detuvo ese proceso.
- La búsqueda real no siempre pone de primera la dirección correcta: con "Carrera 70 # 44-21, Laureles, Medellín", el primer resultado fue "Cr 44 70-21", en otra zona. Por eso importan la lista de resultados y la confirmación del punto.
- Hallazgo anterior a esta funcionalidad, sin corregir: con DevTools activo, Spring escribe en el log los valores rechazados por una validación, que pueden incluir direcciones, correos o contraseñas. Se evita con `spring.mvc.log-resolved-exception=false`.
- El servicio simulado y los datos temporales se borraron. Las tarifas y los restaurantes quedaron con sus valores originales.
