package com.maximiliano.sistema_agropecuario.auth;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class BootstrapAdministrador implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final UsuarioService service;
    private final Validator validator;
    @Value("${app.bootstrap.email}") private String email;
    @Value("${app.bootstrap.password}") private String password;
    @Value("${app.bootstrap.nombre}") private String nombre;
    @Value("${app.bootstrap.apellido}") private String apellido;

    @Override public void run(ApplicationArguments args) {
        if (usuarios.existsByRol(RolUsuario.ADMINISTRADOR)) return;
        if (email.isBlank() && password.isBlank()) return;
        RegistroRequest datos = new RegistroRequest(nombre, apellido, email, password);
        if (!validator.validate(datos).isEmpty())
            throw new IllegalStateException("Configure ADMIN_EMAIL válido y ADMIN_PASSWORD de 12 a 72 caracteres");
        service.crear(datos, RolUsuario.ADMINISTRADOR, true);
    }
}
