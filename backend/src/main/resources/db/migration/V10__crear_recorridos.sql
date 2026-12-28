-- Con qué salió cada pedido. Los despachados antes de esta tabla no tienen fila
CREATE TABLE recorridos (
    pedido_id     BIGINT PRIMARY KEY REFERENCES pedidos (id),
    -- Con la aceleración incluida: un cambio de configuración no mueve los que ya salieron
    velocidad_kmh NUMERIC NOT NULL CHECK (velocidad_kmh > 0),
    -- Puntos en orden, del restaurante al cliente. Nula si el servicio de mapas no la entregó
    ruta          JSONB
);
