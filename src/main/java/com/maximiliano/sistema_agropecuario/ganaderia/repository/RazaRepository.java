package com.maximiliano.sistema_agropecuario.ganaderia.repository;

import com.maximiliano.sistema_agropecuario.ganaderia.entity.Raza;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.Especie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RazaRepository extends JpaRepository<Raza, Long> {
    List<Raza> findByEspecie(Especie especie);
}
