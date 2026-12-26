package com.maximiliano.sistema_agropecuario.comun.dto;

import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmpleadoRequestDTO(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "El apellido es obligatorio") @Size(max = 100) String apellido,
        @NotNull(message = "El rol es obligatorio")RolEmpleado rolEmpleado
        ) {
}
