package com.maximiliano.sistema_agropecuario.comun.dto;

import com.maximiliano.sistema_agropecuario.comun.enums.TipoInsumo;

public record InsumoResponseDTO(
        Long id,
        String nombre,
        TipoInsumo tipoInsumo,
        String unidadMedida,
        Boolean activo
) {
}
