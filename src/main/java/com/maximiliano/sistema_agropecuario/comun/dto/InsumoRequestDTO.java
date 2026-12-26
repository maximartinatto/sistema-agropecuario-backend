package com.maximiliano.sistema_agropecuario.comun.dto;

import com.maximiliano.sistema_agropecuario.comun.enums.TipoInsumo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InsumoRequestDTO(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 255) String nombre,
        @NotNull(message = "El tipo es obligatorio")TipoInsumo tipoInsumo,
        @NotBlank(message = "La unidad de medida es obligatoria") @Size(max = 255) String unidadMedida
        ) {
}
