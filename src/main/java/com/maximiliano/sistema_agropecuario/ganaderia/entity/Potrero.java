package com.maximiliano.sistema_agropecuario.ganaderia.entity;

import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "potrero")
@Getter
@Setter
@NoArgsConstructor

public class Potrero extends BaseEntity {
    private String nombre;

    @Column(name = "superficie_ha")
    private Double superficieHa;

    private Integer capacidad;
}
