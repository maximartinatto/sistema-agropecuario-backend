package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.RazaDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Raza;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RazaMapper {
    RazaDTO toDTO(Raza raza);

    Raza toEntity(RazaDTO dto);
}
