package com.maximiliano.sistema_agropecuario.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/usuarios") @RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarios;
    @GetMapping public List<UsuarioResponse> listar() { return usuarios.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody CrearUsuarioRequest datos) {
        return usuarios.crear(datos.datos(), datos.rol(), true);
    }
    public record EstadoRequest(@NotNull Boolean activo) { }
    @PatchMapping("/{id}/estado") public UsuarioResponse estado(@PathVariable Long id,
            @Valid @RequestBody EstadoRequest datos, Authentication auth) {
        return usuarios.cambiarActivo(id, datos.activo(), auth.getName());
    }
}
