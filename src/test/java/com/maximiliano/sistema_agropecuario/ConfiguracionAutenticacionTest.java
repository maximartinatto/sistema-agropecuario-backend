package com.maximiliano.sistema_agropecuario;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.util.UUID;

/** Credencial efímera compartida por las pruebas; no representa una cuenta real. */
abstract class ConfiguracionAutenticacionTest {
    protected static final String PASSWORD_TEST = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void administradorDePrueba(DynamicPropertyRegistry properties) {
        properties.add("app.bootstrap.email", () -> "admin@agro.test");
        properties.add("app.bootstrap.password", () -> PASSWORD_TEST);
    }
}
