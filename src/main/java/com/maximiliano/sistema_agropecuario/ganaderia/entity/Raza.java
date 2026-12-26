package com.maximiliano.sistema_agropecuario.ganaderia.entity;

import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "raza")
@Getter
@Setter
@NoArgsConstructor
public class Raza extends BaseEntity {
    private String nombre;

    @Enumerated(EnumType.STRING)
    private Especie especie;
}
