    package com.k4.drogueria.repository;

    import com.k4.drogueria.model.Bodega;
    import org.springframework.data.jpa.repository.JpaRepository;

    import java.math.BigDecimal;
    import java.util.List;

    // consulta y guarda bodegas
    public interface BodegaRepository extends JpaRepository<Bodega, Long> {

        // Existencia: dice si ya existe una bodega con ese nombre (boolean)
        boolean existsByNombre(String nombre);

        // Busqueda: bodegas de una ciudad
        List<Bodega> findByCiudadId(Long ciudadId);

        // Busqueda: bodegas de un encargado
        List<Bodega> findByEncargadoId(Long encargadoId);

        // IsNull: bodegas sin encargado (IS NULL)
        List<Bodega> findByEncargadoIsNull();

        // Containing + IgnoreCase: nombre que contenga el texto (LIKE %texto%)
        List<Bodega> findByNombreContainingIgnoreCase(String texto);

        // GreaterThanEqual: capacidad mayor o igual (>=)
        List<Bodega> findByCapacidadGreaterThanEqual(BigDecimal capacidad);

        // OrderBy: todas ordenadas por nombre (OrderByNombreAsc)
        List<Bodega> findAllByOrderByNombreAsc();
    }
