-- Solo se aplica con el perfil local, después de los restaurantes de ejemplo.
-- Pedidos entregados y calificados de La Hamburguesería. Arepas La Trasnochada queda sin calificaciones.
-- Las indicaciones identifican cada pedido: así no se repiten aunque el script se ejecute otra vez. Se insertan sin pasar por la aplicación y no avisan.
-- 12 calificaciones que suman 51: el promedio exacto es 4,25. Once tienen comentario.
WITH datos (numero, correo, puntaje, comentario) AS (VALUES
    (1, 'cliente1@pideya.local', 5, 'La mejor hamburguesa del barrio.'),
    (2, 'cliente2@pideya.local', 5, 'Llegó caliente y a tiempo.'),
    (3, 'cliente1@pideya.local', 4, 'Muy buena, aunque le faltó salsa.'),
    (4, 'cliente2@pideya.local', 3, 'Cumple, sin más.'),
    (5, 'cliente1@pideya.local', 5, NULL),
    (6, 'cliente2@pideya.local', 4, 'Buen sabor y buena porción.'),
    (7, 'cliente1@pideya.local', 4, 'El pan estaba fresco.'),
    (8, 'cliente2@pideya.local', 5, 'Volveré a pedir.'),
    (9, 'cliente1@pideya.local', 3, 'Tardó más de lo que esperaba.'),
    (10, 'cliente2@pideya.local', 4, 'La limonada muy rica.'),
    (11, 'cliente1@pideya.local', 5, 'Excelente, como siempre.'),
    (12, 'cliente2@pideya.local', 4, 'Bien empacada.')
), nuevos AS (
    INSERT INTO pedidos (usuario_id, estado, restaurante_id, restaurante_nombre, direccion, indicaciones, latitud,
                         longitud, distancia_km, subtotal, costo_envio, descuento, total, tiempo_estimado_minutos,
                         restaurante_latitud, restaurante_longitud)
    SELECT u.id, 'ENTREGADO', r.id, r.nombre, 'Carrera 65 # 30-45, Belén, Medellín',
           'Pedido de ejemplo ' || d.numero, 6.2325, -75.5865, 2.4, 18000, 4000, 0, 22000, 25,
           r.latitud, r.longitud
    FROM datos d
    JOIN usuarios u ON u.correo = d.correo
    JOIN usuarios ur ON ur.correo = 'restaurante1@pideya.local'
    JOIN restaurantes r ON r.usuario_id = ur.id
    WHERE r.latitud IS NOT NULL
      AND NOT EXISTS (SELECT 1 FROM pedidos p WHERE p.indicaciones = 'Pedido de ejemplo ' || d.numero)
    ORDER BY d.numero
    RETURNING id, restaurante_id, indicaciones
), ejemplos AS (
    SELECT n.id, n.restaurante_id, d.puntaje, d.comentario,
           TIMESTAMPTZ '2026-12-01 17:00:00+00' + d.numero * INTERVAL '1 day' AS creado
    FROM nuevos n
    JOIN datos d ON n.indicaciones = 'Pedido de ejemplo ' || d.numero
), lineas AS (
    INSERT INTO lineas_pedido (pedido_id, nombre_producto, precio, cantidad)
    SELECT id, 'Clásica', 18000, 1 FROM ejemplos
), cambios AS (
    INSERT INTO cambios_estado_pedido (pedido_id, estado, fecha)
    SELECT e.id, c.estado, e.creado + c.minutos * INTERVAL '1 minute'
    FROM ejemplos e
    CROSS JOIN (VALUES ('CREADO', 0), ('PAGADO', 1), ('ACEPTADO', 3), ('EN_PREPARACION', 5), ('EN_CAMINO', 20),
                       ('ENTREGADO', 25)) AS c (estado, minutos)
), cobros AS (
    INSERT INTO pagos (pedido_id, valor, resultado, ultimos_digitos, numero_aprobacion, fecha)
    SELECT id, 22000, 'APROBADO', '4242', 'EJEMPLO-' || id, creado + INTERVAL '1 minute' FROM ejemplos
)
INSERT INTO calificaciones (pedido_id, restaurante_id, puntaje, comentario, creada_en)
SELECT id, restaurante_id, puntaje, comentario, creado + INTERVAL '1 hour' FROM ejemplos ORDER BY creado;
