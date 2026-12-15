package com.k4.drogueria.repository;

import com.k4.drogueria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

// consulta y guarda productos
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Existencia + And: evita repetir el mismo producto (boolean)
    boolean existsByNombreAndMarcaAndPresentacion(String nombre, String marca, String presentacion);

    // Busqueda: productos de una categoria
    List<Producto> findByCategoriaId(Long categoriaId);

    // Containing + IgnoreCase: nombre que contenga el texto (LIKE %texto%)
    List<Producto> findByNombreContainingIgnoreCase(String texto);

    // Between: precio entre dos valores (BETWEEN)
    List<Producto> findByPrecioBetween(BigDecimal minimo, BigDecimal maximo);

    // OrderBy: todos ordenados por nombre (OrderByNombreAsc)
    List<Producto> findAllByOrderByNombreAsc();

    // Limit: los 5 mas caros (Top5 = LIMIT 5, OrderByPrecioDesc)
    List<Producto> findTop5ByOrderByPrecioDesc();
}