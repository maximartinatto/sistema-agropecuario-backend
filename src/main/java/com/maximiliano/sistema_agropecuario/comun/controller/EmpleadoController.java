package com.maximiliano.sistema_agropecuario.comun.controller;

import com.maximiliano.sistema_agropecuario.comun.dto.*;
import com.maximiliano.sistema_agropecuario.comun.service.EmpleadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/empleados") @RequiredArgsConstructor
public class EmpleadoController {
    private final EmpleadoService empleados;
    @GetMapping public List<EmpleadoResponseDTO> listar(@RequestParam(defaultValue = "false") boolean todos) {
        return todos ? empleados.listarTodos() : empleados.listarEmpleadosActivos();
    }
    @GetMapping("/{id}") public EmpleadoResponseDTO obtener(@PathVariable Long id) { return empleados.obtenerEmpleadoPorId(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponseDTO crear(@Valid @RequestBody EmpleadoRequestDTO datos) { return empleados.crearEmpleado(datos); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponseDTO actualizar(@PathVariable Long id, @Valid @RequestBody EmpleadoRequestDTO datos) {
        return empleados.actualizarEmpleado(id, datos);
    }
    @PatchMapping("/{id}/estado") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void estado(@PathVariable Long id, @Valid @RequestBody com.maximiliano.sistema_agropecuario.auth.UsuarioController.EstadoRequest datos) {
        if (datos.activo()) empleados.reactivar(id); else empleados.desactivar(id);
    }
}
