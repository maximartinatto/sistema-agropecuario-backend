package com.maximiliano.sistema_agropecuario.ganaderia.service;

import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import com.maximiliano.sistema_agropecuario.comun.entity.Insumo;
import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;
import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.comun.exception.RolInvalidoException;
import com.maximiliano.sistema_agropecuario.comun.repository.EmpleadoRepository;
import com.maximiliano.sistema_agropecuario.comun.repository.InsumoRepository;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioRequestDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.dto.RegistroSanitarioResponseDTO;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.Animal;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroSanitario;
import com.maximiliano.sistema_agropecuario.ganaderia.mapper.RegistroSanitarioMapper;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.AnimalRepository;
import com.maximiliano.sistema_agropecuario.ganaderia.repository.RegistroSanitarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RegistroSanitarioServiceImplentacion implements RegistroSanitarioService {

    private final RegistroSanitarioRepository registroSanitarioRepository;
    private final AnimalRepository animalRepository;
    private final EmpleadoRepository empleadoRepository;
    private final InsumoRepository insumoRepository;
    private final RegistroSanitarioMapper registroSanitarioMapper;

    @Override
    public RegistroSanitarioResponseDTO registrar(RegistroSanitarioRequestDTO dto) {
        validarFechas(dto);
        Animal animal = buscarAnimal(dto.animalId());
        Empleado empleado = buscarYValidarVeterinario(dto.empleadoId());
        Insumo insumo = buscarInsumo(dto.insumoId());

        RegistroSanitario registro = registroSanitarioMapper.toEntity(dto);
        registro.setAnimal(animal);
        registro.setAplicadoPor(empleado);
        registro.setInsumo(insumo);

        RegistroSanitario guardado = registroSanitarioRepository.save(registro);
        return registroSanitarioMapper.toResponseDTO(guardado);
    }

    @Override
    public RegistroSanitarioResponseDTO actualizar(Long id, RegistroSanitarioRequestDTO dto) {
        validarFechas(dto);
        RegistroSanitario registro = registroSanitarioRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("RegistroSanitario", id));
        Animal animal = buscarAnimal(dto.animalId());
        Empleado empleado = buscarYValidarVeterinario(dto.empleadoId());
        Insumo insumo = buscarInsumo(dto.insumoId());

        registro.setAnimal(animal);
        registro.setTipoSanitario(dto.tipoSanitario());
        registro.setFecha(dto.fecha());
        registro.setProximaDosis(dto.proximaDosis());
        registro.setAplicadoPor(empleado);
        registro.setInsumo(insumo);
        registro.setObservaciones(dto.observaciones());

        return registroSanitarioMapper.toResponseDTO(registroSanitarioRepository.save(registro));
    }

    @Override
    @Transactional
    public RegistroSanitarioResponseDTO obtenerRegistroPorId(Long id) {
        RegistroSanitario registro = registroSanitarioRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("RegistroSanitario", id));

        return registroSanitarioMapper.toResponseDTO(registro);
    }

    @Override
    @Transactional
    public List<RegistroSanitarioResponseDTO> listarPorAnimal(Long animalId) {
        if (!animalRepository.existsById(animalId)) {
            throw RecursoNoEncontradoException.de("Animal", animalId);
        }

        return registroSanitarioRepository.findByAnimalIdOrderByFechaDesc(animalId).stream()
                .map(registroSanitarioMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void eliminarRegistro(Long id) {
        if (!registroSanitarioRepository.existsById(id)) {
            throw RecursoNoEncontradoException.de("RegistroSanitario", id);
        }

        registroSanitarioRepository.deleteById(id);
    }

    private Animal buscarAnimal(Long animalId) {
        return animalRepository.findById(animalId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Animal", animalId));
    }

    private Empleado buscarYValidarVeterinario(Long empleadoId) {
        Empleado empleado = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Empleado", empleadoId));
        if (empleado.getRol() != RolEmpleado.VETERINARIO || !Boolean.TRUE.equals(empleado.getActivo())) {
            throw new RolInvalidoException(
                    "Solo un empleado con rol VETERINARIO puede aplicar un registro sanitario. "
                    + "Rol actual: " + empleado.getRol()
            );
        }

        return empleado;
    }

    private Insumo buscarInsumo(Long insumoId) {
        Insumo insumo = insumoRepository.findById(insumoId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Insumo", insumoId));
        if (!Boolean.TRUE.equals(insumo.getActivo())) throw new IllegalArgumentException("El insumo está inactivo");
        return insumo;
    }

    private void validarFechas(RegistroSanitarioRequestDTO dto) {
        if (dto.proximaDosis() != null && dto.proximaDosis().isBefore(dto.fecha()))
            throw new IllegalArgumentException("La próxima dosis no puede ser anterior a la aplicación");
    }
}
