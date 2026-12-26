package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PotreroDTO(
        Long id,
        @NotBlank(message = "El nombre del potrero es obligatorio") @Size(max = 255) String nombre,
        @NotNull @Positive(message = "La superficie debe ser mayor a 0") Double superficieHa,
        @NotNull @Positive(message = "La capacidad debe ser mayor a 0") Integer capacidad
) {
}
