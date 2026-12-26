package com.maximiliano.sistema_agropecuario.auth;

import com.maximiliano.sistema_agropecuario.comun.entity.BaseEntity;
import com.maximiliano.sistema_agropecuario.comun.entity.Empleado;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor
public class Usuario extends BaseEntity {
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RolUsuario rol;
    @Column(nullable = false)
    private boolean activo;
    @Column(nullable = false)
    private long versionSesion;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false, unique = true)
    private Empleado empleado;
}
