package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.EquinoRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.EquinoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Equino;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {RazaMapper.class, PotreroMapper.class})
public interface EquinoMapper {
    @Mapping(target = "estadoAnimal", source = "estado")
    EquinoResponseDTO toResponseDTO(Equino equino);

    @Mapping(target = "raza", ignore = true)
    @Mapping(target = "potrero", ignore = true)
    @Mapping(target = "estado", ignore = true)
    Equino toEntity(EquinoRequestDTO dto);
}
