-- Sin valores por defecto: si ya hubiera pedidos, falla en lugar de inventar sus datos
ALTER TABLE pedidos
    -- El que vio el cliente en el resumen
    ADD COLUMN tiempo_estimado_minutos INTEGER NOT NULL CHECK (tiempo_estimado_minutos >= 0),
    ADD COLUMN restaurante_latitud DOUBLE PRECISION NOT NULL CHECK (restaurante_latitud BETWEEN -90 AND 90),
    ADD COLUMN restaurante_longitud DOUBLE PRECISION NOT NULL CHECK (restaurante_longitud BETWEEN -180 AND 180);
