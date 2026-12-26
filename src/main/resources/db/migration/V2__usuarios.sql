CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(32) NOT NULL,
    activo BOOLEAN NOT NULL,
    version_sesion BIGINT NOT NULL DEFAULT 0,
    empleado_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (empleado_id) REFERENCES empleado(id)
);
CREATE INDEX idx_sanitario_proxima_dosis ON registro_sanitario(proxima_dosis);
CREATE INDEX idx_reproductivo_fecha_parto ON registro_reproductivo(fecha_parto_estimada);
