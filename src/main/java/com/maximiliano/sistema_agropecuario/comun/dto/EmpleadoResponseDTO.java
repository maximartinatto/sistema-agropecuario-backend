package com.maximiliano.sistema_agropecuario.comun.dto;

import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;

public record EmpleadoResponseDTO(
        Long id,
        String nombre,
        String apellido,
        RolEmpleado rolEmpleado,
        Boolean activo
) {
}
