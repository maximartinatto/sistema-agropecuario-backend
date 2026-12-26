package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.BovinoRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.BovinoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Bovino;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {RazaMapper.class, PotreroMapper.class})
public interface BovinoMapper {
    @Mapping(target = "estadoAnimal", source = "estado")
    BovinoResponseDTO toResponseDTO(Bovino bovino);

    @Mapping(target = "raza", ignore = true)
    @Mapping(target = "potrero", ignore = true)
    @Mapping(target = "estado", ignore = true)
    Bovino toEntity(BovinoRequestDTO dto);
}
