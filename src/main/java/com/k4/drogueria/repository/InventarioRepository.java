package com.k4.drogueria.repository;

import com.k4.drogueria.dto.response.StockBodegaResponse;
import com.k4.drogueria.model.Inventario;
import com.k4.drogueria.model.Producto;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Consulta y guarda cuanto hay de cada producto en cada bodega
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    // Cuanto hay de un producto en una bodega
    Optional<Inventario> findByProductoIdAndBodegaId(Long productoId, Long bodegaId);

    // Lock: bloquea la fila mientras se cambia el stock
    // asi dos movimientos a la vez no se pisan
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select i from Inventario i
        where i.producto.id = :productoId and i.bodega.id = :bodegaId
        """)
    Optional<Inventario> buscarParaActualizar(
            @Param("productoId") Long productoId,
            @Param("bodegaId") Long bodegaId
    );

    // Todo el stock de una bodega
    List<Inventario> findByBodegaId(Long bodegaId);

    // Stock de un producto en todas las bodegas
    List<Inventario> findByProductoId(Long productoId);

    // Stock bajo en registros individuales de inventario
    List<Inventario> findByCantidadLessThan(Integer cantidad);

    // Stock bajo de una bodega especifica
    List<Inventario> findByBodegaIdAndCantidadLessThan(Long bodegaId, Integer cantidad);

    // Suma el stock de un producto en todas las bodegas
    @Query("""
        select coalesce(sum(i.cantidad), 0L)
        from Inventario i
        where i.producto.id = :productoId
        """)
    Long stockTotalPorProducto(@Param("productoId") Long productoId);

    // Productos cuyo stock total en todas las bodegas es menor al limite
    @Query("""
        select p
        from Producto p
        where (
            select coalesce(sum(i.cantidad), 0L)
            from Inventario i
            where i.producto.id = p.id
        ) < :limite
        """)
    List<Producto> productosConStockTotalBajo(@Param("limite") Integer limite);

    // Stock total de cada bodega, incluyendo las que estan en cero
    @Query("""
        select new com.k4.drogueria.dto.response.StockBodegaResponse(
            b.id, b.nombre, coalesce(sum(i.cantidad), 0L))
        from Bodega b left join Inventario i on i.bodega.id = b.id
        group by b.id, b.nombre
        order by b.nombre
        """)
    List<StockBodegaResponse> stockTotalPorBodega();
}
