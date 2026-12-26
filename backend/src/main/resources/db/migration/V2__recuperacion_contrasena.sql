ALTER TABLE usuarios ADD COLUMN version_contrasena INTEGER NOT NULL DEFAULT 0;

CREATE TABLE tokens_recuperacion (
    usuario_id BIGINT PRIMARY KEY REFERENCES usuarios (id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    vence_en   TIMESTAMPTZ NOT NULL
);
