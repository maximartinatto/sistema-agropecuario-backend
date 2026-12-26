package com.maximiliano.sistema_agropecuario.comun.controller;

import com.maximiliano.sistema_agropecuario.comun.dto.*;
import com.maximiliano.sistema_agropecuario.comun.service.InsumoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/insumos") @RequiredArgsConstructor
public class InsumoController {
    private final InsumoService insumos;
    @GetMapping public List<InsumoResponseDTO> listar(@RequestParam(defaultValue = "false") boolean todos) {
        return todos ? insumos.listarTodos() : insumos.listarActivos();
    }
    @GetMapping("/{id}") public InsumoResponseDTO obtener(@PathVariable Long id) { return insumos.obtenerPorId(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public InsumoResponseDTO crear(@Valid @RequestBody InsumoRequestDTO datos) { return insumos.crear(datos); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public InsumoResponseDTO actualizar(@PathVariable Long id, @Valid @RequestBody InsumoRequestDTO datos) { return insumos.actualizar(id, datos); }
    @PatchMapping("/{id}/estado") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void estado(@PathVariable Long id, @Valid @RequestBody com.maximiliano.sistema_agropecuario.auth.UsuarioController.EstadoRequest datos) {
        if (datos.activo()) insumos.reactivar(id); else insumos.desactivar(id);
    }
}
