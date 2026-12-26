package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RazaDTO(
        Long id,
        @NotBlank(message = "El nombre de la raza es obligatorio") @Size(max = 255) String nombre,
        @NotNull(message = "La especie es obligatoria") Especie especie
        ) {
}
