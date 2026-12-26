package com.maximiliano.sistema_agropecuario.comun.entity;

import com.maximiliano.sistema_agropecuario.comun.enums.RolEmpleado;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "empleado")
@Getter
@Setter
@NoArgsConstructor
public class Empleado extends BaseEntity {
    private String nombre;

    private String apellido;

    @Enumerated(EnumType.STRING)
    private RolEmpleado rol;

    private Boolean activo = true;
}
