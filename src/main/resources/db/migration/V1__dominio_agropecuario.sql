CREATE TABLE IF NOT EXISTS empleado (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    nombre VARCHAR(255), apellido VARCHAR(255), rol VARCHAR(32), activo BOOLEAN
);
CREATE TABLE IF NOT EXISTS insumo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    nombre VARCHAR(255), tipo VARCHAR(32), unidad_medida VARCHAR(255), activo BOOLEAN
);
CREATE TABLE IF NOT EXISTS raza (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    nombre VARCHAR(255), especie VARCHAR(32)
);
CREATE TABLE IF NOT EXISTS potrero (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    nombre VARCHAR(255), superficie_ha DOUBLE, capacidad INTEGER
);
CREATE TABLE IF NOT EXISTS animal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    identificador VARCHAR(255) NOT NULL, fecha_nacimiento DATE,
    sexo VARCHAR(32), peso DECIMAL(38,2), estado VARCHAR(32),
    raza_id BIGINT NOT NULL, potrero_id BIGINT,
    CONSTRAINT fk_animal_raza FOREIGN KEY (raza_id) REFERENCES raza(id),
    CONSTRAINT fk_animal_potrero FOREIGN KEY (potrero_id) REFERENCES potrero(id)
);
CREATE TABLE IF NOT EXISTS bovino (
    id BIGINT PRIMARY KEY, categoria_bovino VARCHAR(32), aptitud_bovino VARCHAR(32),
    CONSTRAINT fk_bovino_animal FOREIGN KEY (id) REFERENCES animal(id)
);
CREATE TABLE IF NOT EXISTS equino (
    id BIGINT PRIMARY KEY, pelaje VARCHAR(255), disciplina VARCHAR(255), pedigree BOOLEAN,
    CONSTRAINT fk_equino_animal FOREIGN KEY (id) REFERENCES animal(id)
);
CREATE TABLE IF NOT EXISTS registro_sanitario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    animal_id BIGINT NOT NULL, tipo_sanitario VARCHAR(32), fecha DATE, proxima_dosis DATE,
    empleado_id BIGINT NOT NULL, insumo_id BIGINT NOT NULL, observaciones VARCHAR(255),
    CONSTRAINT fk_sanitario_animal FOREIGN KEY (animal_id) REFERENCES animal(id),
    CONSTRAINT fk_sanitario_empleado FOREIGN KEY (empleado_id) REFERENCES empleado(id),
    CONSTRAINT fk_sanitario_insumo FOREIGN KEY (insumo_id) REFERENCES insumo(id)
);
CREATE TABLE IF NOT EXISTS registro_reproductivo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_creacion DATETIME(6), fecha_actualizacion DATETIME(6),
    madre_id BIGINT NOT NULL, padre_id BIGINT, fecha_servicio DATE,
    tipo_servicio VARCHAR(32), fecha_parto_estimada DATE, resultado VARCHAR(32),
    CONSTRAINT fk_reproductivo_madre FOREIGN KEY (madre_id) REFERENCES animal(id),
    CONSTRAINT fk_reproductivo_padre FOREIGN KEY (padre_id) REFERENCES animal(id)
);
