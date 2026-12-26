package com.maximiliano.sistema_agropecuario.auth;

import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final UsuarioService usuarios;
    @GetMapping("/csrf") public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }
    @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> registrar(@Valid @RequestBody RegistroRequest datos) {
        usuarios.registrar(datos);
        return Map.of("mensaje", "Registro recibido. Un administrador debe aprobar su cuenta antes de iniciar sesión.");
    }
    @GetMapping("/me") public UsuarioResponse me(Authentication auth) { return usuarios.actual(auth.getName()); }

    public record PasswordRequest(@NotBlank String actual,
            @NotBlank @Size(min = 12, max = 72) String nueva) { }
    @PostMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@Valid @RequestBody PasswordRequest datos, Authentication auth,
                         HttpServletRequest request, HttpServletResponse response) {
        usuarios.cambiarPassword(auth.getName(), datos.actual(), datos.nueva());
        new SecurityContextLogoutHandler().logout(request, response, auth);
    }
}
