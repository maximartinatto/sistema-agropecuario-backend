package com.maximiliano.sistema_agropecuario.comun.service;

import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoResponseDTO;

import java.util.List;

public interface EmpleadoService {
    EmpleadoResponseDTO crearEmpleado(EmpleadoRequestDTO dto);

    EmpleadoResponseDTO actualizarEmpleado(Long id, EmpleadoRequestDTO dto);

    EmpleadoResponseDTO obtenerEmpleadoPorId(Long id);

    List<EmpleadoResponseDTO> listarEmpleadosActivos();

    List<EmpleadoResponseDTO> listarTodos();

    void desactivar(Long id);

    void reactivar(Long id);
}
