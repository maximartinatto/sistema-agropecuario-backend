package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.PotreroDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Potrero;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PotreroMapper {
    PotreroDTO toDTO(Potrero potrero);

    Potrero toEntity(PotreroDTO dto);
}
