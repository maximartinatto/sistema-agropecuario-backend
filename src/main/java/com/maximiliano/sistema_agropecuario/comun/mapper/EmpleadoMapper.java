package com.maximiliano.sistema_agropecuario.comun.mapper;


import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoResponseDTO;
import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper {
    @Mapping(target = "rolEmpleado", source = "rol")
    EmpleadoResponseDTO toResponseDTO(Empleado empleado);

    @Mapping(target = "rol", source = "rolEmpleado")
    Empleado toEntity(EmpleadoRequestDTO dto);
}
