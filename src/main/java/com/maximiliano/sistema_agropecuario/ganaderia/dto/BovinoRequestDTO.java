package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.AptitudBovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.CategoriaBovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Sexo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BovinoRequestDTO(
        @NotBlank(message = "El identificador (caravana) es obligatorio") @Size(max = 255) String identificador,
        @NotNull(message = "La fecha de nacimiento es obligatoria") @PastOrPresent LocalDate fechaNacimiento,
        @NotNull(message = "El sexo es obligatorio")Sexo sexo,
        @PositiveOrZero BigDecimal peso,
        @NotNull(message = "La raza es obligatoria") Long razaId,
        Long potreroId,
        @NotNull(message = "La categoria es obligatoria")CategoriaBovino categoriaBovino,
        @NotNull(message = "La aptitud es obligatoria")AptitudBovino aptitudBovino
        ) {
    public BovinoRequestDTO { if (identificador != null) identificador = identificador.strip(); }
}
