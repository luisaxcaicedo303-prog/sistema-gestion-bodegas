    package com.k4.drogueria.repository;

    import com.k4.drogueria.model.Bodega;
    import org.springframework.data.jpa.repository.JpaRepository;

    import java.math.BigDecimal;
    import java.util.List;

    // consulta y guarda bodegas
    public interface BodegaRepository extends JpaRepository<Bodega, Long> {

        // Dice si ya existe una bodega con ese nombre (boolean)
        boolean existsByNombre(String nombre);

        // Bodegas de una ciudad
        List<Bodega> findByCiudadId(Long ciudadId);

        // Bodegas de un encargado
        List<Bodega> findByEncargadoId(Long encargadoId);

        // Bodegas sin encargado (IS NULL)
        List<Bodega> findByEncargadoIsNull();

        // Nombre que contenga el texto (LIKE %texto%)
        List<Bodega> findByNombreContainingIgnoreCase(String texto);

        // Capacidad mayor o igual (>=)
        List<Bodega> findByCapacidadGreaterThanEqual(BigDecimal capacidad);

        // Todas ordenadas por nombre (OrderByNombreAsc)
        List<Bodega> findAllByOrderByNombreAsc();
    }
