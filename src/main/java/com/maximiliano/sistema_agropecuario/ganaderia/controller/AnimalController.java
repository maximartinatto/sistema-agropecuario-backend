package com.maximiliano.sistema_agropecuario.ganaderia.controller;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.*;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;
import com.maximiliano.sistema_agropecuario.ganaderia.service.AnimalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/animales") @RequiredArgsConstructor
public class AnimalController {
    private final AnimalService animales;
    @GetMapping public List<AnimalResponseDTO> listar(@RequestParam(required = false) EstadoAnimal estado) {
        return estado == null ? animales.listarTodos() : animales.listarPorEstado(estado);
    }
    @GetMapping("/{id}") public AnimalResponseDTO obtener(@PathVariable Long id) { return animales.obtenerPorId(id); }
    @GetMapping("/bovinos/{id}") public BovinoResponseDTO bovino(@PathVariable Long id) { return animales.obtenerBovino(id); }
    @GetMapping("/equinos/{id}") public EquinoResponseDTO equino(@PathVariable Long id) { return animales.obtenerEquino(id); }
    @PostMapping("/bovinos") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BovinoResponseDTO bovino(@Valid @RequestBody BovinoRequestDTO datos) { return animales.crearBovino(datos); }
    @PostMapping("/equinos") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EquinoResponseDTO equino(@Valid @RequestBody EquinoRequestDTO datos) { return animales.crearEquino(datos); }
    @PutMapping("/bovinos/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BovinoResponseDTO editarBovino(@PathVariable Long id, @Valid @RequestBody BovinoRequestDTO datos) {
        return animales.actualizarBovino(id, datos);
    }
    @PutMapping("/equinos/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EquinoResponseDTO editarEquino(@PathVariable Long id, @Valid @RequestBody EquinoRequestDTO datos) {
        return animales.actualizarEquino(id, datos);
    }
    public record EstadoRequest(@NotNull EstadoAnimal estado) { }
    @PatchMapping("/{id}/estado") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest datos) { animales.cambiarEstado(id, datos.estado()); }
}
