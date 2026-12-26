package com.maximiliano.sistema_agropecuario.ganaderia.mapper;


import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroReproductivo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegistroReproductivoMapper {
    @Mapping(target = "madreId", source = "madre.id")
    @Mapping(target = "madreIdentificador", source = "madre.identificador")
    @Mapping(target = "padreId", source = "padre.id")
    @Mapping(target = "padreIdentificador", source = "padre.identificador")
    @Mapping(target = "resultadoReproductivo", source = "resultado")
    RegistroReproductivoResponseDTO toResponseDTO(RegistroReproductivo registroReproductivo);

    @Mapping(target = "madre", ignore = true)
    @Mapping(target = "padre", ignore = true)
    @Mapping(target = "resultado", ignore = true)
    RegistroReproductivo toEntity(RegistroReproductivoRequestDTO dto);
}
