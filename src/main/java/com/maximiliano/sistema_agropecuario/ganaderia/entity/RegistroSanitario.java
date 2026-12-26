package com.maximiliano.sistema_agropecuario.ganaderia.entity;


import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import com.maximiliano.sistema_agropecuario.comun.entity.Insumo;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoSanitario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "registro_sanitario")
@Getter
@Setter
@NoArgsConstructor
public class RegistroSanitario extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Enumerated(EnumType.STRING)
    private TipoSanitario tipoSanitario;

    private LocalDate fecha;

    @Column(name = "proxima_dosis")
    private LocalDate proximaDosis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado aplicadoPor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    private String observaciones;
}
