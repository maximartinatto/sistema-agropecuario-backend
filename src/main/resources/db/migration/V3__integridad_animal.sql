-- También adapta las tablas creadas antes de incorporar Flyway.
ALTER TABLE animal MODIFY COLUMN potrero_id BIGINT NULL;
CREATE UNIQUE INDEX uk_animal_identificador ON animal(identificador);
