package com.k4.drogueria.repository;

import com.k4.drogueria.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// consulta y guarda ciudades
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    // Busqueda: ciudades de un departamento
    List<Ciudad> findByDepartamentoId(Long departamentoId);

    // Containing + IgnoreCase: nombre que contenga el texto (LIKE %texto%)
    List<Ciudad> findByNombreContainingIgnoreCase(String texto);
}