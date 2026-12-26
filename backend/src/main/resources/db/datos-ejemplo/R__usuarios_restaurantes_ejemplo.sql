-- Solo se aplica con el perfil local, después de los usuarios de ejemplo. No pisa cambios ya hechos.
INSERT INTO restaurantes (usuario_id, nombre, descripcion, tipo_comida, telefono, direccion, pedido_minimo,
                          latitud, longitud, estado)
SELECT u.id, r.nombre, r.descripcion, r.tipo_comida, r.telefono, r.direccion, r.pedido_minimo,
       r.latitud, r.longitud, 'ACTIVO'
FROM (VALUES
    ('restaurante1@pideya.local', 'La Hamburguesería', 'Hamburguesas artesanales a la parrilla', 'HAMBURGUESAS',
     '6041234567', 'Carrera 70 # 44-21, Laureles, Medellín', 15000, 6.2447, -75.5916),
    ('restaurante2@pideya.local', 'Arepas La Trasnochada', 'Arepas rellenas hasta la madrugada', 'AREPAS',
     '3001234567', 'Calle 10 # 40-15, El Poblado, Medellín', 12000, 6.2088, -75.5679)
) AS r (correo, nombre, descripcion, tipo_comida, telefono, direccion, pedido_minimo, latitud, longitud)
JOIN usuarios u ON u.correo = r.correo
ON CONFLICT DO NOTHING;

INSERT INTO horarios (restaurante_id, dia, apertura, cierre)
SELECT re.id, d.dia, h.apertura::time, h.cierre::time
FROM (VALUES
    ('restaurante1@pideya.local', '11:00', '22:00'),
    ('restaurante2@pideya.local', '18:00', '02:00')
) AS h (correo, apertura, cierre)
JOIN usuarios u ON u.correo = h.correo
JOIN restaurantes re ON re.usuario_id = u.id
CROSS JOIN (VALUES ('LUNES'), ('MARTES'), ('MIERCOLES'), ('JUEVES'), ('VIERNES'), ('SABADO'), ('DOMINGO')) AS d (dia)
ON CONFLICT DO NOTHING;

INSERT INTO categorias (restaurante_id, nombre)
SELECT re.id, c.nombre
FROM (VALUES
    ('restaurante1@pideya.local', 'Hamburguesas'),
    ('restaurante1@pideya.local', 'Bebidas'),
    ('restaurante2@pideya.local', 'Arepas'),
    ('restaurante2@pideya.local', 'Bebidas')
) AS c (correo, nombre)
JOIN usuarios u ON u.correo = c.correo
JOIN restaurantes re ON re.usuario_id = u.id
ON CONFLICT DO NOTHING;

INSERT INTO productos (restaurante_id, categoria_id, nombre, descripcion, precio, disponible)
SELECT ca.restaurante_id, ca.id, p.nombre, p.descripcion, p.precio, p.disponible
FROM (VALUES
    ('restaurante1@pideya.local', 'Hamburguesas', 'Clásica', 'Carne, queso, lechuga y tomate', 18000, TRUE),
    ('restaurante1@pideya.local', 'Hamburguesas', 'Doble queso', 'Doble carne y doble queso', 24000, TRUE),
    ('restaurante1@pideya.local', 'Hamburguesas', 'Vegetariana', 'Medallón de lentejas y aguacate', 19000, FALSE),
    ('restaurante1@pideya.local', 'Bebidas', 'Limonada natural', NULL, 6000, TRUE),
    ('restaurante2@pideya.local', 'Arepas', 'Arepa de chócolo', 'Con quesito', 9000, TRUE),
    ('restaurante2@pideya.local', 'Arepas', 'Arepa mixta', 'Carne, pollo y queso', 16000, TRUE),
    ('restaurante2@pideya.local', 'Arepas', 'Arepa de chicharrón', NULL, 14000, FALSE),
    ('restaurante2@pideya.local', 'Bebidas', 'Aguapanela', NULL, 4000, TRUE)
) AS p (correo, categoria, nombre, descripcion, precio, disponible)
JOIN usuarios u ON u.correo = p.correo
JOIN restaurantes re ON re.usuario_id = u.id
JOIN categorias ca ON ca.restaurante_id = re.id AND ca.nombre = p.categoria
ON CONFLICT DO NOTHING;
