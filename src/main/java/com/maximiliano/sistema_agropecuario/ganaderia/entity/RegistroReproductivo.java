package com.maximiliano.sistema_agropecuario.ganaderia.entity;


import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.ResultadoReproductivo;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.TipoServicio;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "registro_reproductivo")
@Getter
@Setter
@NoArgsConstructor
public class RegistroReproductivo extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "madre_id", nullable = false)
    private Animal madre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "padre_id")
    private Animal padre;

    @Column(name = "fecha_servicio")
    private LocalDate fechaServicio;

    @Enumerated(EnumType.STRING)
    private TipoServicio tipoServicio;

    @Column(name = "fecha_parto_estimada")
    private LocalDate fechaPartoEstimada;

    @Enumerated(EnumType.STRING)
    private ResultadoReproductivo resultado;
}
