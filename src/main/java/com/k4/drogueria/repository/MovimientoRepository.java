package com.k4.drogueria.repository;

import com.k4.drogueria.dto.response.ProductoMovidoResponse;
import com.k4.drogueria.model.Movimiento;
import com.k4.drogueria.model.enums.TipoMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

// consulta y guarda movimientos (entrada, salida, transferencia)
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    // Movimientos entre dos fechas (BETWEEN)
    List<Movimiento> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta);

    // Movimientos de un tipo entre dos fechas
    List<Movimiento> findByTipoAndFechaBetween(TipoMovimiento tipo, LocalDateTime desde, LocalDateTime hasta);

    // Movimientos de un tipo
    List<Movimiento> findByTipo(TipoMovimiento tipo);

    // Movimientos hechos por un usuario
    List<Movimiento> findByUsuarioId(Long usuarioId);

    // Cuantos movimientos hay de un tipo (long)
    long countByTipo(TipoMovimiento tipo);

    // Todos, el mas reciente primero (OrderByFechaDesc)
    List<Movimiento> findAllByOrderByFechaDesc();

    // Los 10 mas recientes (Top10 = LIMIT 10)
    List<Movimiento> findTop10ByOrderByFechaDesc();

    // Movimientos donde la bodega es origen o destino (Or)
    @Query("""
            select m from Movimiento m
            where m.bodegaOrigen.id = :bodegaId or m.bodegaDestino.id = :bodegaId
            order by m.fecha desc
            """)
    List<Movimiento> movimientosDeBodega(@Param("bodegaId") Long bodegaId);

    // Reporte, productos mas movidos (pasa PageRequest.of(0, 5) para los 5 primeros)
    @Query("""
            select new com.k4.drogueria.dto.response.ProductoMovidoResponse(
                d.producto.id, d.producto.nombre, sum(d.cantidad))
            from DetalleMovimiento d
            group by d.producto.id, d.producto.nombre
            order by sum(d.cantidad) desc
            """)
    List<ProductoMovidoResponse> productosMasMovidos(Pageable pageable);
}