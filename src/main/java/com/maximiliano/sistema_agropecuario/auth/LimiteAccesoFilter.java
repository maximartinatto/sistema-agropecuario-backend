package com.maximiliano.sistema_agropecuario.auth;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class LimiteAccesoFilter extends OncePerRequestFilter {
    private record Intentos(long inicio, int cantidad) { }
    private final Map<String, Intentos> intentos = new HashMap<>();
    private final RespuestaSeguridad respuestas;
    private synchronized boolean permitir(String clave, int limite) {
        long ahora = System.currentTimeMillis();
        intentos.entrySet().removeIf(e -> ahora - e.getValue().inicio() >= 60_000);
        Intentos previo = intentos.get(clave);
        if (previo == null && intentos.size() >= 10_000) return false;
        Intentos actual = previo == null ? new Intentos(ahora, 1) : new Intentos(previo.inicio(), previo.cantidad() + 1);
        intentos.put(clave, actual);
        return actual.cantidad() <= limite;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                               FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("POST".equals(request.getMethod()) && (path.equals("/api/auth/login") || path.equals("/api/auth/registro"))) {
            if (!permitir(request.getRemoteAddr() + path, path.endsWith("login") ? 10 : 5)) {
                response.setHeader("Retry-After", "60");
                respuestas.error(response, 429, "Demasiados intentos. Espere un minuto");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
