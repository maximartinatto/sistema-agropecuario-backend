package com.maximiliano.sistema_agropecuario.auth;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import java.util.List;

public class UsuarioPrincipal extends User {
    private static final long serialVersionUID = 1L;
    private final long versionSesion;
    public UsuarioPrincipal(Usuario usuario) {
        super(usuario.getEmail(), usuario.getPasswordHash(),
                usuario.isActivo() && Boolean.TRUE.equals(usuario.getEmpleado().getActivo()),
                true, true, true, List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())));
        versionSesion = usuario.getVersionSesion();
    }
    public long versionSesion() { return versionSesion; }
}
