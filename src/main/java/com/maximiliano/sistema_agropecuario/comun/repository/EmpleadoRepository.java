package com.maximiliano.sistema_agropecuario.comun.repository;

import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    List<Empleado> findByRol(RolEmpleado rolEmpleado);

    List<Empleado> findByActivoTrue();
}
