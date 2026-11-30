
ALTER TABLE usuario
ADD COLUMN correo_verificado INTEGER NOT NULL DEFAULT 0
CHECK (correo_verificado IN (0, 1));


UPDATE usuario
SET correo_verificado = 1;


CREATE TABLE codigo_verificacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    codigo_hash TEXT NOT NULL,
    fecha_creacion TEXT NOT NULL,
    fecha_expiracion TEXT NOT NULL,
    usado INTEGER NOT NULL DEFAULT 0
        CHECK (usado IN (0, 1)),

    FOREIGN KEY (usuario_id)
        REFERENCES usuario(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_codigo_verificacion_usuario
ON codigo_verificacion(usuario_id);

CREATE INDEX idx_codigo_verificacion_expiracion
ON codigo_verificacion(fecha_expiracion);

ALTER TABLE codigo_verificacion
ADD COLUMN intentos INTEGER NOT NULL DEFAULT 0
CHECK (intentos >= 0);