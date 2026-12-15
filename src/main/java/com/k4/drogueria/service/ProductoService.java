package com.k4.drogueria.service;

import com.k4.drogueria.exception.ConflictoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.request.ProductoRequest;
import com.k4.drogueria.dto.response.HistorialPrecioResponse;
import com.k4.drogueria.dto.response.ProductoResponse;
import com.k4.drogueria.mapper.HistorialPrecioMapper;
import com.k4.drogueria.mapper.ProductoMapper;
import com.k4.drogueria.model.Categoria;
import com.k4.drogueria.model.HistorialPrecio;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.repository.CategoriaRepository;
import com.k4.drogueria.repository.HistorialPrecioRepository;
import com.k4.drogueria.repository.ProductoRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// contiene la logica de negocio de los productos
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final HistorialPrecioRepository historialPrecioRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoMapper productoMapper;
    private final HistorialPrecioMapper historialPrecioMapper;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            HistorialPrecioRepository historialPrecioRepository,
            UsuarioRepository usuarioRepository,
            ProductoMapper productoMapper,
            HistorialPrecioMapper historialPrecioMapper
    ) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.historialPrecioRepository = historialPrecioRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoMapper = productoMapper;
        this.historialPrecioMapper = historialPrecioMapper;
    }

    // registrar un producto
    @Transactional
    public ProductoResponse registrar(ProductoRequest request) {

        String nombre = request.nombre().strip();
        String marca = request.marca().strip();
        String presentacion = request.presentacion().strip();

        // no se repite el mismo producto (nombre, marca y presentacion)
        if (productoRepository.existsByNombreAndMarcaAndPresentacion(
                nombre, marca, presentacion)) {
            throw new ConflictoException(
                    "Ya existe un producto con ese nombre, marca y presentación"
            );
        }

        Categoria categoria = buscarCategoria(request.categoriaId());

        Producto producto = productoMapper.toEntity(request, categoria);
        Producto productoGuardado = productoRepository.save(producto);

        return productoMapper.toResponse(productoGuardado);
    }

    // consultar todos los productos
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {

        List<Producto> productos = productoRepository.findAllByOrderByNombreAsc();

        return productoMapper.toResponseList(productos);
    }

    // consultar un producto por su id
    @Transactional(readOnly = true)
    public ProductoResponse buscarPorId(Long id) {

        Producto producto = obtenerProducto(id);

        return productoMapper.toResponse(producto);
    }

    // buscar productos por categoria
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorCategoria(Long categoriaId) {

        List<Producto> productos = productoRepository.findByCategoriaId(categoriaId);

        return productoMapper.toResponseList(productos);
    }

    // buscar productos por nombre
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorNombre(String nombre) {

        List<Producto> productos =
                productoRepository.findByNombreContainingIgnoreCase(nombre.strip());

        return productoMapper.toResponseList(productos);
    }

    // buscar productos con precio entre dos valores
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorRangoDePrecio(
            BigDecimal minimo,
            BigDecimal maximo
    ) {

        if (minimo == null || maximo == null) {
            throw new ReglaNegocioException(
                    "El precio minimo y el maximo son obligatorios"
            );
        }

        if (minimo.signum() < 0 || maximo.signum() < 0) {
            throw new ReglaNegocioException(
                    "Los precios no pueden ser negativos"
            );
        }

        if (minimo.compareTo(maximo) > 0) {
            throw new ReglaNegocioException(
                    "El precio minimo no puede ser mayor que el maximo"
            );
        }

        return productoMapper.toResponseList(
                productoRepository.findByPrecioBetween(minimo, maximo)
        );
    }

    // los 5 productos mas caros
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarMasCaros() {

        return productoMapper.toResponseList(
                productoRepository.findTop5ByOrderByPrecioDesc()
        );
    }

    // actualizar los datos de un producto
    // si cambia el precio, guarda el cambio en el historial
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request, Long usuarioId) {

        Producto producto = obtenerProducto(id);

        String nombre = request.nombre().strip();
        String marca = request.marca().strip();
        String presentacion = request.presentacion().strip();

        // solo se revisa si cambio nombre, marca o presentacion
        boolean cambioIdentidad =
                !(producto.getNombre().equalsIgnoreCase(nombre)
                        && producto.getMarca().equalsIgnoreCase(marca)
                        && producto.getPresentacion().equalsIgnoreCase(presentacion));

        if (cambioIdentidad
                && productoRepository.existsByNombreAndMarcaAndPresentacion(
                nombre, marca, presentacion)) {
            throw new ConflictoException(
                    "Ya existe otro producto con ese nombre, marca y presentación"
            );
        }

        Categoria categoria = buscarCategoria(request.categoriaId());

        // se guarda el precio de antes porque updateEntity lo cambia
        BigDecimal precioAnterior = producto.getPrecio();

        productoMapper.updateEntity(producto, request, categoria);
        Producto productoActualizado = productoRepository.save(producto);

        // compareTo y no equals: 4500 y 4500.00 son el mismo precio
        if (precioAnterior.compareTo(request.precio()) != 0) {
            guardarHistorial(productoActualizado, precioAnterior, request, usuarioId);
        }

        return productoMapper.toResponse(productoActualizado);
    }

    // eliminar un producto
    @Transactional
    public void eliminar(Long id) {

        Producto producto = obtenerProducto(id);

        productoRepository.delete(producto);
    }

    // cambios de precio de un producto, el mas reciente primero
    @Transactional(readOnly = true)
    public List<HistorialPrecioResponse> historialDeProducto(Long productoId) {

        obtenerProducto(productoId); // valida que exista

        return historialPrecioMapper.toResponseList(
                historialPrecioRepository.findByProductoIdOrderByFechaCambioDesc(productoId)
        );
    }

    // cambios de precio entre dos fechas, incluyendo los dos dias completos
    @Transactional(readOnly = true)
    public List<HistorialPrecioResponse> historialPorFechas(LocalDate desde, LocalDate hasta) {

        if (desde == null || hasta == null) {
            throw new ReglaNegocioException(
                    "Las fechas inicial y final son obligatorias"
            );
        }

        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha inicial no puede ser posterior a la final"
            );
        }

        List<HistorialPrecio> cambios = historialPrecioRepository
                .findByFechaCambioBetween(
                        desde.atStartOfDay(),        // 00:00:00 del primer dia
                        hasta.atTime(23, 59, 59)     // 23:59:59 del ultimo dia
                )
                .stream()
                .sorted(Comparator.comparing(HistorialPrecio::getFechaCambio).reversed())
                .toList();

        return historialPrecioMapper.toResponseList(cambios);
    }

    // ---------- apoyo ----------

    // guarda un cambio de precio en el historial
    private void guardarHistorial(
            Producto producto,
            BigDecimal precioAnterior,
            ProductoRequest request,
            Long usuarioId
    ) {

        HistorialPrecio historial = new HistorialPrecio();
        historial.setProducto(producto);
        historial.setPrecioAnterior(precioAnterior);
        historial.setPrecioNuevo(request.precio());
        historial.setUsuario(usuarioRepository.getReferenceById(usuarioId));

        // el motivo es opcional
        String motivo = request.motivo() == null ? "" : request.motivo().strip();
        historial.setMotivo(motivo.isEmpty() ? null : motivo);

        historialPrecioRepository.save(historial);
    }

    // buscar un producto y validar que exista
    private Producto obtenerProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un producto con el ID: " + id
                ));
    }

    // buscar una categoria y validar que exista
    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una categoría con el ID: " + categoriaId
                ));
    }
}
