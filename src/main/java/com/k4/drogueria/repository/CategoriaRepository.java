package com.k4.drogueria.repository;

import com.k4.drogueria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// consulta y guarda categorias
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Existencia: dice si ya existe una categoria con ese nombre (boolean)
    boolean existsByNombre(String nombre);

}