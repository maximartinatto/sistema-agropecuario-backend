package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoServicio;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record RegistroReproductivoRequestDTO(
        @NotNull(message = "La madre es obligatoria") Long madreId,
        Long padreId,
        @NotNull(message = "La fecha de servicio es obligatoria") @PastOrPresent LocalDate fechaServicio,
        @NotNull(message = "El tipo de servicio es obligatorio")TipoServicio tipoServicio,
        LocalDate fechaPartoEstimada
        ) {
}
