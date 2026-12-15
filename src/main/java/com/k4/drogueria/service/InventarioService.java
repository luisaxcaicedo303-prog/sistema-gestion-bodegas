package com.k4.drogueria.service;

import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.response.InventarioResponse;
import com.k4.drogueria.dto.response.ProductoResponse;
import com.k4.drogueria.mapper.InventarioMapper;
import com.k4.drogueria.mapper.ProductoMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.Inventario;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.InventarioRepository;
import com.k4.drogueria.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Reglas del inventario: cuanto hay de cada producto en cada bodega
@Service
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final BodegaRepository bodegaRepository;
    private final InventarioMapper inventarioMapper;
    private final ProductoMapper productoMapper;

    public InventarioService(
            InventarioRepository inventarioRepository,
            ProductoRepository productoRepository,
            BodegaRepository bodegaRepository,
            InventarioMapper inventarioMapper,
            ProductoMapper productoMapper
    ) {
        this.inventarioRepository = inventarioRepository;
        this.productoRepository = productoRepository;
        this.bodegaRepository = bodegaRepository;
        this.inventarioMapper = inventarioMapper;
        this.productoMapper = productoMapper;
    }

    // ---------- consultas ----------

    // todo el stock de una bodega
    @Transactional(readOnly = true)
    public List<InventarioResponse> listarPorBodega(Long bodegaId) {

        obtenerBodega(bodegaId); // revisa que exista

        return inventarioMapper.toResponseList(
                inventarioRepository.findByBodegaId(bodegaId)
        );
    }

    // el stock de un producto en todas las bodegas
    @Transactional(readOnly = true)
    public List<InventarioResponse> listarPorProducto(Long productoId) {

        obtenerProducto(productoId); // revisa que exista

        return inventarioMapper.toResponseList(
                inventarioRepository.findByProductoId(productoId)
        );
    }

    // cuanto hay de un producto en una bodega (0 si no tiene registro)
    @Transactional(readOnly = true)
    public InventarioResponse consultar(Long productoId, Long bodegaId) {

        Producto producto = obtenerProducto(productoId);
        Bodega bodega = obtenerBodega(bodegaId);

        return inventarioRepository
                .findByProductoIdAndBodegaId(productoId, bodegaId)
                .map(inventarioMapper::toResponse)
                .orElseGet(() -> new InventarioResponse(
                        producto.getId(),
                        producto.getNombre(),
                        bodega.getId(),
                        bodega.getNombre(),
                        0
                ));
    }

    // stock bajo: registros de inventario con menos unidades que el limite
    @Transactional(readOnly = true)
    public List<InventarioResponse> listarStockBajo(Integer limite) {

        return inventarioMapper.toResponseList(
                inventarioRepository.findByCantidadLessThan(limite)
        );
    }

    // stock bajo en una bodega
    @Transactional(readOnly = true)
    public List<InventarioResponse> listarStockBajoPorBodega(Long bodegaId, Integer limite) {

        obtenerBodega(bodegaId); // revisa que exista

        return inventarioMapper.toResponseList(
                inventarioRepository.findByBodegaIdAndCantidadLessThan(bodegaId, limite)
        );
    }

    // productos con stock bajo en al menos una bodega
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductosConStockBajo(Integer limite) {

        return productoMapper.toResponseList(
                inventarioRepository.productosConStockBajo(limite)
        );
    }

    // stock total de un producto en todas las bodegas
    @Transactional(readOnly = true)
    public Long stockTotalDeProducto(Long productoId) {

        obtenerProducto(productoId); // revisa que exista

        return inventarioRepository.stockTotalPorProducto(productoId);
    }

    // ---------- cambios de stock (los usa MovimientoService) ----------

    // sube el stock de un producto en una bodega; crea el registro si no existe
    @Transactional
    public void aumentarStock(Producto producto, Bodega bodega, Integer cantidad) {

        // revisa que lo nuevo quepa en la bodega
        Long ocupado = inventarioRepository.stockTotalDeBodega(bodega.getId());
        BigDecimal totalNuevo = BigDecimal.valueOf(ocupado + cantidad);

        if (totalNuevo.compareTo(bodega.getCapacidad()) > 0) {
            throw new ReglaNegocioException(
                    "No hay espacio suficiente en " + bodega.getNombre()
                            + " (capacidad: " + bodega.getCapacidad()
                            + ", ocupado: " + ocupado + ")"
            );
        }

        Inventario inventario = inventarioRepository
                .buscarParaActualizar(producto.getId(), bodega.getId())
                .orElseGet(() -> {
                    Inventario nuevo = new Inventario();
                    nuevo.setProducto(producto);
                    nuevo.setBodega(bodega);
                    nuevo.setCantidad(0);
                    return nuevo;
                });

        inventario.setCantidad(inventario.getCantidad() + cantidad);

        inventarioRepository.save(inventario);
    }

    // baja el stock de un producto en una bodega; no deja bajar de cero
    @Transactional
    public void disminuirStock(Producto producto, Bodega bodega, Integer cantidad) {

        Inventario inventario = inventarioRepository
                .buscarParaActualizar(producto.getId(), bodega.getId())
                .orElseThrow(() -> new ReglaNegocioException(
                        "No hay stock de " + producto.getNombre()
                                + " en " + bodega.getNombre()
                ));

        if (inventario.getCantidad() < cantidad) {
            throw new ReglaNegocioException(
                    "No hay stock suficiente de " + producto.getNombre()
                            + " en " + bodega.getNombre()
                            + " (hay " + inventario.getCantidad() + ")"
            );
        }

        inventario.setCantidad(inventario.getCantidad() - cantidad);

        inventarioRepository.save(inventario);
    }

    // ---------- apoyo ----------

    // buscar un producto (si no existe, da error)
    private Producto obtenerProducto(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un producto con el ID: " + id
                ));
    }

    // buscar una bodega (si no existe, da error)
    private Bodega obtenerBodega(Long id) {

        return bodegaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una bodega con el ID: " + id
                ));
    }
}