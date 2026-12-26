package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.*;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;

import java.util.List;

public interface AnimalService {
    EquinoResponseDTO crearEquino(EquinoRequestDTO dto);

    BovinoResponseDTO crearBovino(BovinoRequestDTO dto);

    EquinoResponseDTO actualizarEquino(Long id, EquinoRequestDTO dto);

    BovinoResponseDTO actualizarBovino(Long id, BovinoRequestDTO dto);

    AnimalResponseDTO obtenerPorId(Long id);
    BovinoResponseDTO obtenerBovino(Long id);
    EquinoResponseDTO obtenerEquino(Long id);

    List<AnimalResponseDTO> listarTodos();

    List<AnimalResponseDTO> listarPorEstado(EstadoAnimal estado);

    /** Soft delete: cambia el estado en vez de borrar la fila (hay historial sanitario/reproductivo atado). */
    void cambiarEstado(Long id, EstadoAnimal nuevoEstado);
}
