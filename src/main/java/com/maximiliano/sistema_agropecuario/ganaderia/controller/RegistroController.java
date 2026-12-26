package com.maximiliano.sistema_agropecuario.ganaderia.controller;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.*;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.ResultadoReproductivo;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.*;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.*;
import com.maximiliano.sistema_agropecuario.ganaderia.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api") @RequiredArgsConstructor @Transactional(readOnly = true)
public class RegistroController {
    private final RegistroSanitarioService sanidad;
    private final RegistroReproductivoService reproduccion;
    private final RegistroSanitarioRepository sanitarios;
    private final RegistroReproductivoRepository reproductivos;
    private final RegistroSanitarioMapper sanitarioMapper;
    private final RegistroReproductivoMapper reproductivoMapper;

    @GetMapping("/sanidad") public List<RegistroSanitarioResponseDTO> sanidad(@RequestParam(required = false) Long animalId) {
        return animalId == null ? sanitarios.findAll(org.springframework.data.domain.Sort.by("fecha").descending()).stream().map(sanitarioMapper::toResponseDTO).toList()
                : sanidad.listarPorAnimal(animalId);
    }
    @GetMapping("/sanidad/{id}") public RegistroSanitarioResponseDTO sanitario(@PathVariable Long id) { return sanidad.obtenerRegistroPorId(id); }
    @PostMapping("/sanidad") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public RegistroSanitarioResponseDTO registrarSanidad(@Valid @RequestBody RegistroSanitarioRequestDTO datos) { return sanidad.registrar(datos); }
    @PutMapping("/sanidad/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')") @Transactional
    public RegistroSanitarioResponseDTO editarSanidad(@PathVariable Long id, @Valid @RequestBody RegistroSanitarioRequestDTO datos) { return sanidad.actualizar(id, datos); }
    @DeleteMapping("/sanidad/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')") @Transactional
    public void borrarSanidad(@PathVariable Long id) { sanidad.eliminarRegistro(id); }

    @GetMapping("/reproduccion") public List<RegistroReproductivoResponseDTO> reproduccion(@RequestParam(required = false) Long madreId) {
        return madreId == null ? reproductivos.findAll(org.springframework.data.domain.Sort.by("fechaServicio").descending()).stream().map(reproductivoMapper::toResponseDTO).toList()
                : reproduccion.listarRegistroPorMadre(madreId);
    }
    @GetMapping("/reproduccion/{id}") public RegistroReproductivoResponseDTO reproductivo(@PathVariable Long id) { return reproduccion.obtenerRegistroPorId(id); }
    @PostMapping("/reproduccion") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public RegistroReproductivoResponseDTO registrarReproduccion(@Valid @RequestBody RegistroReproductivoRequestDTO datos) { return reproduccion.registrar(datos); }
    @PutMapping("/reproduccion/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')") @Transactional
    public RegistroReproductivoResponseDTO editarReproduccion(@PathVariable Long id, @Valid @RequestBody RegistroReproductivoRequestDTO datos) { return reproduccion.actualizar(id, datos); }
    public record ResultadoRequest(@NotNull ResultadoReproductivo resultado) { }
    @PatchMapping("/reproduccion/{id}/resultado") @Transactional
    public RegistroReproductivoResponseDTO resultado(@PathVariable Long id, @Valid @RequestBody ResultadoRequest datos) { return reproduccion.actualizarResultado(id, datos.resultado()); }
    @DeleteMapping("/reproduccion/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')") @Transactional
    public void borrarReproduccion(@PathVariable Long id) { reproduccion.eliminar(id); }
}
