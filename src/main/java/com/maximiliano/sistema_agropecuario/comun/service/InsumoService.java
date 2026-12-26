package com.maximiliano.sistema_agropecuario.comun.service;

import com.maximiliano.sistema_agropecuario.comun.dto.InsumoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.InsumoResponseDTO;

import java.util.List;

public interface InsumoService {
    InsumoResponseDTO crear(InsumoRequestDTO dto);

    InsumoResponseDTO actualizar(Long id, InsumoRequestDTO dto);

    InsumoResponseDTO obtenerPorId(Long id);

    List<InsumoResponseDTO> listarActivos();

    List<InsumoResponseDTO> listarTodos();

    void desactivar(Long id);

    void reactivar(Long id);
}
