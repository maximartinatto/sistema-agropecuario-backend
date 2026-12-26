package com.maximiliano.sistema_agropecuario.comun.service;

import com.maximiliano.sistema_agropecuario.comun.dto.InsumoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.InsumoResponseDTO;
import com.maximiliano.sistema_agropecuario.comun.entity.Insumo;
import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.comun.mapper.InsumoMapper;
import com.maximiliano.sistema_agropecuario.comun.repository.InsumoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InsumoServiceImplementacion implements InsumoService{

    private final InsumoRepository insumoRepository;
    private final InsumoMapper insumoMapper;

    @Override
    public InsumoResponseDTO crear(InsumoRequestDTO dto) {
        Insumo insumo = insumoMapper.toEntity(dto);
        insumo.setActivo(true);
        return insumoMapper.toResponseDTO(insumoRepository.save(insumo));
    }

    @Override
    public InsumoResponseDTO actualizar(Long id, InsumoRequestDTO dto) {
        Insumo insumo = buscarOLanzar(id);
        insumo.setNombre(dto.nombre());
        insumo.setTipo(dto.tipoInsumo());
        insumo.setUnidadMedida(dto.unidadMedida());
        return insumoMapper.toResponseDTO(insumoRepository.save(insumo));
    }

    @Override
    @Transactional(readOnly = true)
    public InsumoResponseDTO obtenerPorId(Long id) {
        return insumoMapper.toResponseDTO(buscarOLanzar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsumoResponseDTO> listarActivos() {
        return insumoRepository.findByActivoTrue().stream()
                .map(insumoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsumoResponseDTO> listarTodos() {
        return insumoRepository.findAll().stream()
                .map(insumoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void desactivar(Long id) {
        Insumo insumo = buscarOLanzar(id);
        insumo.setActivo(false);
        insumoRepository.save(insumo);
    }

    @Override
    public void reactivar(Long id) {
        Insumo insumo = buscarOLanzar(id);
        insumo.setActivo(true);
        insumoRepository.save(insumo);
    }

    private Insumo buscarOLanzar(Long id) {
        return insumoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Insumo", id));
    }
}
