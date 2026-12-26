package com.maximiliano.sistema_agropecuario.ganaderia.dto;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoSanitario;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegistroSanitarioRequestDTO(
        @NotNull(message = "El animal es obligatorio") Long animalId,
        @NotNull(message = "El tipo de registro sanitario es obligatorio")TipoSanitario tipoSanitario,
        @NotNull(message = "La fecha es obligatoria") @PastOrPresent LocalDate fecha,
        LocalDate proximaDosis,
        @NotNull(message = "El empleado que aplica el registro es obligatorio") Long empleadoId,
        @NotNull(message = "El insumo utilizado es obligatorio") Long insumoId,
        @Size(max = 255) String observaciones
        ) {
}
