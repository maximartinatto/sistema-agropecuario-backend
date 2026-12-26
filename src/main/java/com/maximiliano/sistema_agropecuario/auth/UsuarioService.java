package com.maximiliano.sistema_agropecuario.auth;

import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;
import com.maximiliano.sistema_agropecuario.comun.exception.*;
import com.maximiliano.sistema_agropecuario.comun.repository.EmpleadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service @RequiredArgsConstructor
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final EmpleadoRepository empleados;
    private final PasswordEncoder passwords;

    public UsuarioResponse registrar(RegistroRequest datos) { return crear(datos, RolUsuario.PEON, false); }

    public UsuarioResponse crear(RegistroRequest datos, RolUsuario rol, boolean activo) {
        String email = datos.email().strip().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmail(email)) throw new RecursoDuplicadoException("El correo ya está registrado");
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña no puede superar 72 bytes UTF-8");
        Empleado empleado = new Empleado();
        empleado.setNombre(datos.nombre().strip());
        empleado.setApellido(datos.apellido().strip());
        empleado.setRol(rol == RolUsuario.ADMINISTRADOR ? RolEmpleado.ADMINISTRADOR : RolEmpleado.PEON);
        empleado.setActivo(activo);
        empleados.save(empleado);
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPasswordHash(passwords.encode(datos.password()));
        usuario.setRol(rol);
        usuario.setActivo(activo);
        usuario.setEmpleado(empleado);
        return UsuarioResponse.de(usuarios.saveAndFlush(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(UsuarioResponse::de).toList(); }

    @Transactional(readOnly = true)
    public UsuarioResponse actual(String email) {
        return UsuarioResponse.de(usuarios.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Sesión inválida")));
    }

    public UsuarioResponse cambiarActivo(Long id, boolean activo, String solicitante) {
        // Orden de bloqueo estable para preservar al menos un administrador activo.
        List<Usuario> administradores = usuarios.bloquearActivosPorRol(RolUsuario.ADMINISTRADOR);
        Usuario usuario = usuarios.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));
        if (!activo && usuario.getEmail().equals(solicitante))
            throw new IllegalArgumentException("No puede desactivar su propia cuenta");
        if (!activo && usuario.isActivo() && usuario.getRol() == RolUsuario.ADMINISTRADOR && administradores.size() <= 1)
            throw new IllegalArgumentException("Debe quedar al menos un administrador activo");
        usuario.setActivo(activo);
        usuario.setVersionSesion(usuario.getVersionSesion() + 1);
        usuario.getEmpleado().setActivo(activo);
        return UsuarioResponse.de(usuario);
    }

    public void cambiarPassword(String email, String actual, String nueva) {
        Usuario usuario = usuarios.findByEmail(email).orElseThrow(() -> new BadCredentialsException("Sesión inválida"));
        if (!passwords.matches(actual, usuario.getPasswordHash()))
            throw new IllegalArgumentException("La contraseña actual es incorrecta");
        if (nueva.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña no puede superar 72 bytes UTF-8");
        usuario.setPasswordHash(passwords.encode(nueva));
        usuario.setVersionSesion(usuario.getVersionSesion() + 1);
    }
}
