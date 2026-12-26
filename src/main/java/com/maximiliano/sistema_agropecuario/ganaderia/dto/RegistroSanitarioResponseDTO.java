package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoResponseDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.InsumoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoSanitario;

import java.time.LocalDate;

public record RegistroSanitarioResponseDTO(
        Long id,
        Long animalId,
        String animalIdentificador,
        TipoSanitario tipoSanitario,
        LocalDate fecha,
        LocalDate proximaDosis,
        EmpleadoResponseDTO empleado,
        InsumoResponseDTO insumo,
        String observaciones
) {
}
