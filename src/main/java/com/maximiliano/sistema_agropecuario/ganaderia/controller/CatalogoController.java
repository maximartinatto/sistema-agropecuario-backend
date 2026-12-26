package com.maximiliano.sistema_agropecuario.ganaderia.controller;

import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.*;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.*;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api") @RequiredArgsConstructor @Transactional
public class CatalogoController {
    private final RazaRepository razas;
    private final PotreroRepository potreros;
    private final RazaMapper razaMapper;
    private final PotreroMapper potreroMapper;
    @GetMapping("/razas") public List<RazaDTO> razas() { return razas.findAll().stream().map(razaMapper::toDTO).toList(); }
    @GetMapping("/potreros") public List<PotreroDTO> potreros() { return potreros.findAll().stream().map(potreroMapper::toDTO).toList(); }
    @PostMapping("/razas") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RazaDTO raza(@Valid @RequestBody RazaDTO datos) {
        var raza = razaMapper.toEntity(datos);
        raza.setId(null);
        return razaMapper.toDTO(razas.save(raza));
    }
    @PutMapping("/razas/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public RazaDTO editarRaza(@PathVariable Long id, @Valid @RequestBody RazaDTO datos) {
        var raza = razas.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Raza", id));
        if (raza.getEspecie() != datos.especie()) throw new IllegalArgumentException("La especie de una raza existente no puede cambiar");
        raza.setNombre(datos.nombre());
        return razaMapper.toDTO(raza);
    }
    @PostMapping("/potreros") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PotreroDTO potrero(@Valid @RequestBody PotreroDTO datos) {
        var potrero = potreroMapper.toEntity(datos);
        potrero.setId(null);
        return potreroMapper.toDTO(potreros.save(potrero));
    }
    @PutMapping("/potreros/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PotreroDTO editarPotrero(@PathVariable Long id, @Valid @RequestBody PotreroDTO datos) {
        var potrero = potreros.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Potrero", id));
        potrero.setNombre(datos.nombre()); potrero.setCapacidad(datos.capacidad()); potrero.setSuperficieHa(datos.superficieHa());
        return potreroMapper.toDTO(potrero);
    }
}
