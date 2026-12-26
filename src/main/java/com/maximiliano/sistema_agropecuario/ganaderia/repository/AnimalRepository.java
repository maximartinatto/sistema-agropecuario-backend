package com.maximiliano.sistema_agropecuario.ganaderia.repository;

import com.maximiliano.sistema_agropecuario.ganaderia.entity.Animal;
import com.maximiliano.sistema_agropecuario.ganaderia.enums.EstadoAnimal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    Optional<Animal> findByIdentificador(String identificador);

    List<Animal> findByEstado(EstadoAnimal estadoAnimal);

    boolean existsByIdentificador(String identificador);
}
