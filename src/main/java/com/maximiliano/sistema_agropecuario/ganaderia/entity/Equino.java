package com.maximiliano.sistema_agropecuario.ganaderia.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "equino")
@Getter
@Setter
@NoArgsConstructor
public class Equino extends Animal {
    private String pelaje;

    private String disciplina;

    private Boolean pedigree = false;
}
