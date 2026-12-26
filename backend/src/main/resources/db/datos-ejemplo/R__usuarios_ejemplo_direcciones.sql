-- Solo se aplica con el perfil local, después de los usuarios de ejemplo. No pisa cambios ya hechos.
-- "Casa" y "Apartamento" tienen cobertura de los restaurantes de ejemplo. "Casa de los papás" queda fuera.
INSERT INTO direcciones (usuario_id, nombre, direccion, indicaciones, latitud, longitud, principal)
SELECT u.id, d.nombre, d.direccion, d.indicaciones, d.latitud, d.longitud, d.principal
FROM (VALUES
    ('cliente1@pideya.local', 'Casa', 'Carrera 65 # 30-45, Belén, Medellín', 'Portería principal',
     6.2325, -75.5865, TRUE),
    ('cliente1@pideya.local', 'Casa de los papás', 'Carrera 50 # 51-20, Parque de Bello, Bello', NULL,
     6.3341, -75.5566, FALSE),
    ('cliente2@pideya.local', 'Apartamento', 'Calle 10 # 34-20, El Poblado, Medellín', 'Apartamento 301',
     6.2092, -75.5655, TRUE)
) AS d (correo, nombre, direccion, indicaciones, latitud, longitud, principal)
JOIN usuarios u ON u.correo = d.correo
ORDER BY d.principal DESC
ON CONFLICT DO NOTHING;
