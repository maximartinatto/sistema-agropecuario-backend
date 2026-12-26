package com.maximiliano.sistema_agropecuario.ganaderia.repository;

import com.maximiliano.sistema_agropecuario.ganaderia.entity.RegistroReproductivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroReproductivoRepository extends JpaRepository<RegistroReproductivo, Long> {
    List<RegistroReproductivo> findByMadreIdOrderByFechaServicioDesc(Long madreId);
}
