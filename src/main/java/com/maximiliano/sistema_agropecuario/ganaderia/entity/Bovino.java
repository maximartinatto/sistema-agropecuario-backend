package com.maximiliano.sistema_agropecuario.ganaderia.entity;

import com.maximiliano.sistema_agropecuario.ganaderia.enums.AptitudBovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.CategoriaBovino;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bovino")
@Getter
@Setter
@NoArgsConstructor
public class Bovino extends Animal {
    @Enumerated(EnumType.STRING)
    private CategoriaBovino categoriaBovino;

    @Enumerated(EnumType.STRING)
    private AptitudBovino aptitudBovino;
}
