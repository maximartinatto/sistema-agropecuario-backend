package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioResponseDTO;

import java.util.List;

public interface RegistroSanitarioService {
    RegistroSanitarioResponseDTO registrar(RegistroSanitarioRequestDTO dto);

    RegistroSanitarioResponseDTO actualizar(Long id, RegistroSanitarioRequestDTO dto);

    RegistroSanitarioResponseDTO obtenerRegistroPorId(Long id);

    List<RegistroSanitarioResponseDTO> listarPorAnimal(Long animalId);

    void eliminarRegistro(Long id);
}
