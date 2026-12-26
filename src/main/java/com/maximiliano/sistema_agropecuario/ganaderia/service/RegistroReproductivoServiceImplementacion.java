package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroReproductivoResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Animal;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroReproductivo;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.ResultadoReproductivo;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Sexo;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.RegistroReproductivoMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.AnimalRepository;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.RegistroReproductivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegistroReproductivoServiceImplementacion implements RegistroReproductivoService{

    private final RegistroReproductivoRepository registroReproductivoRepository;
    private final AnimalRepository animalRepository;
    private final RegistroReproductivoMapper registroReproductivoMapper;

    @Override
    public RegistroReproductivoResponseDTO registrar(RegistroReproductivoRequestDTO dto) {
        Animal madre = buscarYValidarMadre(dto.madreId());
        Animal padre = buscarPadreSiCorresponde(dto.padreId());
        validarServicio(dto, madre, padre);

        RegistroReproductivo registro = registroReproductivoMapper.toEntity(dto);
        registro.setMadre(madre);
        registro.setPadre(padre);
        registro.setResultado(ResultadoReproductivo.PENDIENTE);

        RegistroReproductivo guardado = registroReproductivoRepository.save(registro);
        return registroReproductivoMapper.toResponseDTO(guardado);
    }

    @Override
    public RegistroReproductivoResponseDTO actualizar(Long id, RegistroReproductivoRequestDTO dto) {
        RegistroReproductivo registro = buscarOLanzar(id);

        Animal madre = buscarYValidarMadre(dto.madreId());
        Animal padre = buscarPadreSiCorresponde(dto.padreId());
        validarServicio(dto, madre, padre);

        registro.setMadre(madre);
        registro.setPadre(padre);
        registro.setFechaServicio(dto.fechaServicio());
        registro.setTipoServicio(dto.tipoServicio());
        registro.setFechaPartoEstimada(dto.fechaPartoEstimada());
        // resultado no se toca aca: se actualiza con actualizarResultado()

        return registroReproductivoMapper.toResponseDTO(registroReproductivoRepository.save(registro));
    }

    @Override
    public RegistroReproductivoResponseDTO actualizarResultado(Long id, ResultadoReproductivo resultado) {
        RegistroReproductivo registroReproductivo = buscarOLanzar(id);
        registroReproductivo.setResultado(resultado);
        return registroReproductivoMapper.toResponseDTO(registroReproductivoRepository.save(registroReproductivo));
    }

    @Override
    @Transactional(readOnly = true)
    public RegistroReproductivoResponseDTO obtenerRegistroPorId(Long id) {
        return registroReproductivoMapper.toResponseDTO(buscarOLanzar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<RegistroReproductivoResponseDTO> listarRegistroPorMadre(Long madreId) {
        buscarYValidarMadre(madreId);
        return registroReproductivoRepository.findByMadreIdOrderByFechaServicioDesc(madreId).stream()
                .map(registroReproductivoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!registroReproductivoRepository.existsById(id)) {
            throw RecursoNoEncontradoException.de("RegistroReproductivo", id);
        }
        registroReproductivoRepository.deleteById(id);
    }

    private void validarServicio(RegistroReproductivoRequestDTO dto, Animal madre, Animal padre) {
        if (padre != null && (padre.getSexo() != Sexo.MACHO || padre.getRaza().getEspecie() != madre.getRaza().getEspecie()))
            throw new IllegalArgumentException("El padre debe ser MACHO y de la misma especie que la madre");
        if (dto.fechaPartoEstimada() != null && dto.fechaPartoEstimada().isBefore(dto.fechaServicio()))
            throw new IllegalArgumentException("El parto estimado no puede ser anterior al servicio");
    }

    private RegistroReproductivo buscarOLanzar(Long id) {
        return registroReproductivoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("RegistroReproductivo", id));
    }

    private Animal buscarYValidarMadre(Long madreId) {
        Animal madre = animalRepository.findById(madreId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Animal (madre)", madreId));

        if (madre.getSexo() != Sexo.HEMBRA) {
            throw new IllegalArgumentException("El animal indicado como madre debe ser HEMBRA");
        }

        return madre;
    }

    private Animal buscarPadreSiCorresponde(Long padreId) {
        if (padreId == null) {
            return null;
        }

        return animalRepository.findById(padreId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Animal (padre)", padreId));
    }
}
