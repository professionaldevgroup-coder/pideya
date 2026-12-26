-- Solo se aplica con el perfil local. Las credenciales están en el README.
INSERT INTO usuarios (nombre, correo, contrasena_hash, rol) VALUES
    ('Cliente Uno', 'cliente1@pideya.local', '57602c743bfa872c5c9a9dc5cf15bc5ec166228121997f9d53497041ab9520ed55bc060b1c7184935d02ef0ea8204c77', 'CLIENTE'),
    ('Cliente Dos', 'cliente2@pideya.local', '0c7128ee051a3ea2f4c25bef1e45dd794ce1de032b2d45371bdfc7ac863a94e61dbffa1f8e09c0a9190483760b5ce95e', 'CLIENTE'),
    ('Restaurante Uno', 'restaurante1@pideya.local', '88088707edfc16a50ab7666d7ce2d24ccde2fb97b15eb5c953445d8e5526854ef76ce6cb7af82c20ada8c66c9876aba2', 'RESTAURANTE'),
    ('Restaurante Dos', 'restaurante2@pideya.local', 'd5071281cc5caef1ade87b6fe1c6ff6340627758729a8c8787855d3315605b2816674fd792bd9b7f24ca11d57233e7e2', 'RESTAURANTE'),
    ('SuperAdmin', 'admin@pideya.local', 'e1183e9601af63350efb634dde04375323e01a43869e4825bc0d3f9ac617a6f5015a94f0c3de3af15ed965082b0bff37', 'ADMINISTRADOR')
ON CONFLICT (correo) DO UPDATE SET
    nombre = EXCLUDED.nombre,
    contrasena_hash = EXCLUDED.contrasena_hash,
    rol = EXCLUDED.rol;
