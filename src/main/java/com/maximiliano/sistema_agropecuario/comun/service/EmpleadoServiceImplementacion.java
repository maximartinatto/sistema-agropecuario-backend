package com.maximiliano.sistema_agropecuario.comun.service;

import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoRequestDTO;
import com.maximiliano.sistema_agropecuario.comun.dto.EmpleadoResponseDTO;
import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import com.maximiliano.sistema_agropecuario.comun.exception.RecursoNoEncontradoException;
import com.maximiliano.sistema_agropecuario.comun.mapper.EmpleadoMapper;
import com.maximiliano.sistema_agropecuario.comun.repository.EmpleadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmpleadoServiceImplementacion implements EmpleadoService{

    private final EmpleadoRepository empleadoRepository;
    private final EmpleadoMapper empleadoMapper;
    private final com.maximiliano.sistema_agropecuario.auth.UsuarioRepository usuarios;

    @Override
    public EmpleadoResponseDTO crearEmpleado(EmpleadoRequestDTO dto) {
        Empleado empleado = empleadoMapper.toEntity(dto);
        empleado.setActivo(true);
        return empleadoMapper.toResponseDTO(empleadoRepository.save(empleado));
    }

    @Override
    public EmpleadoResponseDTO actualizarEmpleado(Long id, EmpleadoRequestDTO dto) {
        Empleado empleado = buscarOLanzar(id);
        if (usuarios.existsByEmpleadoId(id) && empleado.getRol() != dto.rolEmpleado())
            throw new IllegalArgumentException("El rol del empleado está vinculado a una cuenta de usuario");
        empleado.setNombre(dto.nombre());
        empleado.setApellido(dto.apellido());
        empleado.setRol(dto.rolEmpleado());
        return empleadoMapper.toResponseDTO(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional(readOnly = true)
    public EmpleadoResponseDTO obtenerEmpleadoPorId(Long id) {
        return empleadoMapper.toResponseDTO(buscarOLanzar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> listarEmpleadosActivos() {
        return empleadoRepository.findByActivoTrue().stream()
                .map(empleadoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> listarTodos() {
        return empleadoRepository.findAll().stream()
                .map(empleadoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public void desactivar(Long id) {
        validarSinCuenta(id);
        Empleado empleado = buscarOLanzar(id);
        empleado.setActivo(false);
        empleadoRepository.save(empleado);
    }

    @Override
    public void reactivar(Long id) {
        validarSinCuenta(id);
        Empleado empleado = buscarOLanzar(id);
        empleado.setActivo(true);
        empleadoRepository.save(empleado);
    }

    private void validarSinCuenta(Long id) {
        if (usuarios.existsByEmpleadoId(id))
            throw new IllegalArgumentException("Gestione el estado de este empleado desde Usuarios");
    }

    private Empleado buscarOLanzar(Long id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Empleado", id));
    }
}
