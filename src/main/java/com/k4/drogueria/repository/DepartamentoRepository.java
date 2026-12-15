package com.k4.drogueria.repository;

import com.k4.drogueria.model.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// consulta los departamentos
public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    // Busca un departamento por su nombre
    Optional<Departamento> findByNombre(String nombre);
}
