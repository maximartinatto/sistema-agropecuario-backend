package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.comun.mapper.EmpleadoMapper;
import com.maximiliano.sistema_agropecuario.comun.mapper.InsumoMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroSanitario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {EmpleadoMapper.class, InsumoMapper.class})
public interface RegistroSanitarioMapper {
    @Mapping(target = "animalId", source = "animal.id")
    @Mapping(target = "animalIdentificador", source = "animal.identificador")
    @Mapping(target = "empleado", source = "aplicadoPor")
    RegistroSanitarioResponseDTO toResponseDTO(RegistroSanitario registroSanitario);

    @Mapping(target = "animal", ignore = true)
    @Mapping(target = "aplicadoPor", ignore = true)
    @Mapping(target = "insumo", ignore = true)
    RegistroSanitario toEntity(RegistroSanitarioRequestDTO dto);
}
