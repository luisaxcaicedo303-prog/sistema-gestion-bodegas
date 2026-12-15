package com.k4.drogueria.repository;

import com.k4.drogueria.model.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;

// consulta los departamentos
public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {
}
