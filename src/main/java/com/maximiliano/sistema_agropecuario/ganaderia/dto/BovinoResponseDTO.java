package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.AptitudBovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.CategoriaBovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Sexo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BovinoResponseDTO(
        Long id,
        String identificador,
        LocalDate fechaNacimiento,
        Sexo sexo,
        BigDecimal peso,
        EstadoAnimal estadoAnimal,
        RazaDTO raza,
        PotreroDTO potrero,
        CategoriaBovino categoriaBovino,
        AptitudBovino aptitudBovino
) {
}
