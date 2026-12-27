-- Solo se aplica con el perfil local, después de los usuarios de ejemplo. No pisa cambios ya hechos.
INSERT INTO cupones (codigo, tipo, valor, compra_minima, inicio, fin, limite_usos, activo)
VALUES
    ('PIDEYA10', 'PORCENTAJE', 10, 20000, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 100, TRUE),
    ('MENOS5000', 'VALOR_FIJO', 5000, 0, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 100, TRUE),
    ('ENVIOGRATIS', 'ENVIO_GRATIS', NULL, 15000, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 100, TRUE),
    ('YAUSADO', 'PORCENTAJE', 20, 0, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 100, TRUE),
    ('AGOTADO', 'VALOR_FIJO', 8000, 0, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 1, TRUE),
    ('VENCIDO', 'PORCENTAJE', 15, 0, '2026-01-01 00:00-05', '2026-02-01 00:00-05', 100, TRUE),
    ('PROXIMO', 'PORCENTAJE', 25, 0, '2029-01-01 00:00-05', '2030-01-01 00:00-05', 100, TRUE),
    ('INACTIVO', 'PORCENTAJE', 30, 0, '2026-01-01 00:00-05', '2030-01-01 00:00-05', 100, FALSE)
ON CONFLICT DO NOTHING;

-- Los dos clientes ya usaron YAUSADO, y cliente2 obtuvo el único uso de AGOTADO
INSERT INTO usos_cupon (cupon_id, usuario_id)
SELECT c.id, u.id
FROM (VALUES
    ('YAUSADO', 'cliente1@pideya.local'),
    ('YAUSADO', 'cliente2@pideya.local'),
    ('AGOTADO', 'cliente2@pideya.local')
) AS uso (codigo, correo)
JOIN cupones c ON c.codigo = uso.codigo
JOIN usuarios u ON u.correo = uso.correo
ON CONFLICT DO NOTHING;
