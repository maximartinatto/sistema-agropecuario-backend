package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.ResultadoReproductivo;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoServicio;

import java.time.LocalDate;

public record RegistroReproductivoResponseDTO(
        Long id,
        Long madreId,
        String madreIdentificador,
        Long padreId,
        String padreIdentificador,
        LocalDate fechaServicio,
        TipoServicio tipoServicio,
        LocalDate fechaPartoEstimada,
        ResultadoReproductivo resultadoReproductivo
) {
}
