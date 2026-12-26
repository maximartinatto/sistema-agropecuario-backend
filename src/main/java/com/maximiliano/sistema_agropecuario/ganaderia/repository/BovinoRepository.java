package com.maximiliano.sistema_agropecuario.ganaderia.repository;

import com.maximiliano.sistema_agropecuario.ganaderia.entity.Bovino;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.CategoriaBovino;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BovinoRepository extends JpaRepository<Bovino, Long> {
    List<Bovino> findByCategoriaBovino(CategoriaBovino categoriaBovino);
}
