package com.maximiliano.sistema_agropecuario.comun.mapper;

import com.maximiliano.sistema_agropecuario.comun.dto.InsumoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.InsumoResponseDTO;
import com.maximiliano.sistema_agropecuario.comun.entity.Insumo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InsumoMapper {
    @Mapping(target = "tipoInsumo", source = "tipo")
    InsumoResponseDTO toResponseDTO(Insumo insumo);

    @Mapping(target = "tipo", source = "tipoInsumo")
    Insumo toEntity(InsumoRequestDTO dto);
}
