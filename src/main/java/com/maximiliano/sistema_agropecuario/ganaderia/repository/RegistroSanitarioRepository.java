package com.maximiliano.sistema_agropecuario.ganaderia.repository;

import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroSanitario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroSanitarioRepository extends JpaRepository<RegistroSanitario, Long> {
    List<RegistroSanitario> findByAnimalIdOrderByFechaDesc(Long animalId);
}
