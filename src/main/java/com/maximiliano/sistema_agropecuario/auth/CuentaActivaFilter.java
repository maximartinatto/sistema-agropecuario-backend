package com.maximiliano.sistema_agropecuario.auth;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@RequiredArgsConstructor
public class CuentaActivaFilter extends OncePerRequestFilter {
    private final UsuarioRepository usuarios;
    private final RespuestaSeguridad respuestas;
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                               FilterChain chain) throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioPrincipal principal) {
            var usuario = usuarios.findByEmail(principal.getUsername());
            if (usuario.isEmpty() || !usuario.get().isActivo()
                    || !Boolean.TRUE.equals(usuario.get().getEmpleado().getActivo())
                    || usuario.get().getVersionSesion() != principal.versionSesion()) {
                SecurityContextHolder.clearContext();
                var session = request.getSession(false);
                if (session != null) session.invalidate();
                respuestas.error(response, 401, "La sesión venció o la cuenta fue desactivada");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
