package com.maximiliano.sistema_agropecuario.ganaderia.mapper;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.AnimalResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Animal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {RazaMapper.class, PotreroMapper.class})
public interface AnimalMapper {
    @Mapping(target = "especie", expression = "java(animal.getRaza().getEspecie().name())")
    @Mapping(target = "estadoAnimal", source = "estado")
    AnimalResponseDTO toResponseDTO(Animal animal);
}
