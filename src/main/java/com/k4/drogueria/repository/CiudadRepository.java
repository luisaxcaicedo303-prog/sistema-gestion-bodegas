package com.k4.drogueria.repository;

import com.k4.drogueria.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// consulta y guarda ciudades
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    // Ciudades de un departamento
    List<Ciudad> findByDepartamentoId(Long departamentoId);

    // Una ciudad por su nombre y departamento
    Optional<Ciudad> findByNombreAndDepartamentoId(String nombre, Long departamentoId);

    // Nombre que contenga el texto (LIKE %texto%)
    List<Ciudad> findByNombreContainingIgnoreCase(String texto);
}