package com.maximiliano.sistema_agropecuario.auth;

import com.maximiliano.sistema_agropecuario.comun.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;

@Component @RequiredArgsConstructor
public class RespuestaSeguridad {
    private final JsonMapper json;
    public void error(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), ErrorResponse.of(status, "Seguridad", mensaje));
    }
    public void usuario(HttpServletResponse response, UsuarioResponse usuario) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), usuario);
    }
}
