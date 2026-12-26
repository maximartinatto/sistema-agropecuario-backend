package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.comun.exception.RecursoDuplicadoException;
import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.*;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.*;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.AnimalMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.BovinoMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.EquinoMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AnimalServiceImplementacion implements AnimalService{

    private final AnimalRepository animalRepository;
    private final EquinoRepository equinoRepository;
    private final BovinoRepository bovinoRepository;
    private final RazaRepository razaRepository;
    private final PotreroRepository potreroRepository;
    private final AnimalMapper animalMapper;
    private final EquinoMapper equinoMapper;
    private final BovinoMapper bovinoMapper;

    @Override
    public EquinoResponseDTO crearEquino(EquinoRequestDTO dto) {
        validarIdentificadorUnico(dto.identificador());
        Raza raza = buscarRaza(dto.razaId());
        validarEspecie(raza, com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie.EQUINO);
        Potrero potrero = buscarPotreroSiCorresponde(dto.potreroId());

        Equino equino = equinoMapper.toEntity(dto);
        equino.setRaza(raza);
        equino.setPotrero(potrero);
        equino.setEstado(EstadoAnimal.ACTIVO);

        return equinoMapper.toResponseDTO(equinoRepository.save(equino));
    }

    @Override
    public BovinoResponseDTO crearBovino(BovinoRequestDTO dto) {
        validarIdentificadorUnico(dto.identificador());
        Raza raza = buscarRaza(dto.razaId());
        validarEspecie(raza, com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie.BOVINO);
        Potrero potrero = buscarPotreroSiCorresponde(dto.potreroId());

        Bovino bovino = bovinoMapper.toEntity(dto);
        bovino.setRaza(raza);
        bovino.setPotrero(potrero);
        bovino.setEstado(EstadoAnimal.ACTIVO);

        return bovinoMapper.toResponseDTO(bovinoRepository.save(bovino));
    }

    @Override
    public EquinoResponseDTO actualizarEquino(Long id, EquinoRequestDTO dto) {
        Equino equino = equinoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Equino", id));
        validarIdentificadorUnicoSiCambio(equino.getIdentificador(), dto.identificador());
        Raza raza = buscarRaza(dto.razaId());
        validarEspecie(raza, com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie.EQUINO);
        Potrero potrero = buscarPotreroSiCorresponde(dto.potreroId());

        equino.setIdentificador(dto.identificador());
        equino.setFechaNacimiento(dto.fechaNacimiento());
        equino.setSexo(dto.sexo());
        equino.setPeso(dto.peso());
        equino.setRaza(raza);
        equino.setPotrero(potrero);
        equino.setPelaje(dto.pelaje());
        equino.setDisciplina(dto.disciplina());
        equino.setPedigree(dto.pedigree());

        return equinoMapper.toResponseDTO(equinoRepository.save(equino));
    }

    @Override
    public BovinoResponseDTO actualizarBovino(Long id, BovinoRequestDTO dto) {
        Bovino bovino = bovinoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Bovino", id));

        validarIdentificadorUnicoSiCambio(bovino.getIdentificador(), dto.identificador());
        Raza raza = buscarRaza(dto.razaId());
        validarEspecie(raza, com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie.BOVINO);
        Potrero potrero = buscarPotreroSiCorresponde(dto.potreroId());

        bovino.setIdentificador(dto.identificador());
        bovino.setFechaNacimiento(dto.fechaNacimiento());
        bovino.setSexo(dto.sexo());
        bovino.setPeso(dto.peso());
        bovino.setRaza(raza);
        bovino.setPotrero(potrero);
        bovino.setCategoriaBovino(dto.categoriaBovino());
        bovino.setAptitudBovino(dto.aptitudBovino());

        return bovinoMapper.toResponseDTO(bovinoRepository.save(bovino));
    }

    @Override
    public AnimalResponseDTO obtenerPorId(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Animal", id));
        return animalMapper.toResponseDTO(animal);
    }

    @Override
    public BovinoResponseDTO obtenerBovino(Long id) {
        return bovinoMapper.toResponseDTO(bovinoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Bovino", id)));
    }

    @Override
    public EquinoResponseDTO obtenerEquino(Long id) {
        return equinoMapper.toResponseDTO(equinoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Equino", id)));
    }

    @Override
    public List<AnimalResponseDTO> listarTodos() {
        return animalRepository.findAll().stream()
                .map(animalMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<AnimalResponseDTO> listarPorEstado(EstadoAnimal estado) {
        return animalRepository.findByEstado(estado).stream()
                .map(animalMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void cambiarEstado(Long id, EstadoAnimal nuevoEstado) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Animal", id));
        animal.setEstado(nuevoEstado);
        animalRepository.save(animal);
    }

    private void validarIdentificadorUnico(String identificador) {
        if (animalRepository.existsByIdentificador(identificador)) {
            throw new RecursoDuplicadoException(
                    "Ya existe un animal registrado con el identificador:  " + identificador
            );
        }
    }

    private void validarIdentificadorUnicoSiCambio(String identificadorActual, String identificadorNuevo) {
        if (!identificadorActual.equals(identificadorNuevo)) {
            validarIdentificadorUnico(identificadorNuevo);
        }
    }

    private void validarEspecie(Raza raza, com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie especie) {
        if (raza.getEspecie() != especie) throw new IllegalArgumentException("La raza no corresponde a la especie del animal");
    }

    private Raza buscarRaza(Long razaId) {
        return razaRepository.findById(razaId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Raza", razaId));
    }

    private Potrero buscarPotreroSiCorresponde(Long potreroId) {
        if (potreroId == null) {
            return null;
        }

        return potreroRepository.findById(potreroId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Potrero", potreroId));
    }
}
