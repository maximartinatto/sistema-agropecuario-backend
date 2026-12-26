package com.maximiliano.sistema_agropecuario.comun.repository;

import com.maximiliano.sistema_agropecuario.comun.entity.Insumo;
import com.maximiliano.sistema_agropecuario.comun.enums.TipoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    List<Insumo> findByTipo(TipoInsumo tipoInsumo);

    List<Insumo> findByActivoTrue();
}
