package com.maximiliano.sistema_agropecuario.auth;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @EntityGraph(attributePaths = "empleado")
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByRol(RolUsuario rol);
    boolean existsByEmpleadoId(Long empleadoId);
    @Override
    @EntityGraph(attributePaths = "empleado")
    List<Usuario> findAll();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.rol = :rol and u.activo = true order by u.id")
    List<Usuario> bloquearActivosPorRol(RolUsuario rol);
    long countByActivoFalse();
}
