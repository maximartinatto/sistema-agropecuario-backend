package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.ResultadoReproductivo;

public interface RegistroReproductivoService {
    RegistroReproductivoResponseDTO registrar(RegistroReproductivoRequestDTO dto);

    RegistroReproductivoResponseDTO actualizar(Long id, RegistroReproductivoRequestDTO dto);

    /** Uso tipico: confirmar prenez/parto semanas despues del servicio, via tacto o ecografia. */
    RegistroReproductivoResponseDTO actualizarResultado(Long id, ResultadoReproductivo resultado);

    RegistroReproductivoResponseDTO obtenerRegistroPorId(Long id);

    java.util.List<RegistroReproductivoResponseDTO> listarRegistroPorMadre(Long madreId);

    void eliminar(Long id);
}
