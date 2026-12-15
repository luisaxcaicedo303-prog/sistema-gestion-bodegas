package com.k4.drogueria.repository;

import com.k4.drogueria.model.HistorialPrecio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// consulta y guarda los cambios de precio
public interface HistorialPrecioRepository extends JpaRepository<HistorialPrecio, Long> {

    // Busqueda + OrderBy: cambios de un producto, el mas reciente primero
    List<HistorialPrecio> findByProductoIdOrderByFechaCambioDesc(Long productoId);

    // Between: cambios entre dos fechas (BETWEEN)
    List<HistorialPrecio> findByFechaCambioBetween(LocalDateTime desde, LocalDateTime hasta);
}