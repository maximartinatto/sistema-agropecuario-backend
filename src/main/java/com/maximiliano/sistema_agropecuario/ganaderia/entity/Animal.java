package com.maximiliano.sistema_agropecuario.ganaderia.entity;

import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Sexo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "animal")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public abstract class Animal extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String identificador; // caravana o chip

    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    private Sexo sexo;

    private BigDecimal peso;

    @Enumerated(EnumType.STRING)
    private EstadoAnimal estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "raza_id", nullable = false)
    private Raza raza;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "potrero_id")
    private Potrero potrero;
}
