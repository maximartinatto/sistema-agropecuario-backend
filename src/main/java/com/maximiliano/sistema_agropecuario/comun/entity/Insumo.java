package com.maximiliano.sistema_agropecuario.comun.entity;

import com.maximiliano.sistema_agropecuario.comun.enums.TipoInsumo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "insumo")
@Getter
@Setter
@NoArgsConstructor
public class Insumo extends BaseEntity {
    private String nombre;

    @Enumerated(EnumType.STRING)
    private TipoInsumo tipo;

    @Column(name = "unidad_medida")
    private String unidadMedida;

    private Boolean activo = true;
}
