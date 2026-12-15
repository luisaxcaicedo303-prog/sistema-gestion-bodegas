package com.k4.drogueria.service;

import com.k4.drogueria.exception.AccesoDenegadoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.request.DetalleRequest;
import com.k4.drogueria.dto.request.MovimientoRequest;
import com.k4.drogueria.dto.response.MovimientoResponse;
import com.k4.drogueria.mapper.MovimientoMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.DetalleMovimiento;
import com.k4.drogueria.model.Movimiento;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.TipoMovimiento;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.MovimientoRepository;
import com.k4.drogueria.repository.ProductoRepository;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Reglas de los movimientos: entradas, salidas y transferencias
// un movimiento no se edita ni se borra: es el historial
@Service
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioService inventarioService;
    private final MovimientoMapper movimientoMapper;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;

    public MovimientoService(
            MovimientoRepository movimientoRepository,
            UsuarioRepository usuarioRepository,
            BodegaRepository bodegaRepository,
            ProductoRepository productoRepository,
            InventarioService inventarioService,
            MovimientoMapper movimientoMapper,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository
    ) {
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.productoRepository = productoRepository;
        this.inventarioService = inventarioService;
        this.movimientoMapper = movimientoMapper;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
    }

    // registrar un movimiento
    // usuarioId es el empleado logueado: el controller lo toma del token
    // si algo falla, no se guarda nada: ni el movimiento ni los cambios de stock
    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request, Long usuarioId) {

        TipoMovimiento tipo = request.tipo();

        validarBodegas(tipo, request.bodegaOrigenId(), request.bodegaDestinoId());
        validarPermisoSobreBodega(usuarioId, tipo, request.bodegaOrigenId(), request.bodegaDestinoId());

        Usuario usuario = obtenerUsuario(usuarioId);

        Bodega origen = request.bodegaOrigenId() == null
                ? null
                : obtenerBodega(request.bodegaOrigenId());
        Bodega destino = request.bodegaDestinoId() == null
                ? null
                : obtenerBodega(request.bodegaDestinoId());

        String observacion = request.observacion();
        if (observacion != null && observacion.isBlank()) {
            observacion = null;
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setTipo(tipo);
        movimiento.setUsuario(usuario);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setObservacion(observacion == null ? null : observacion.strip());

        // un producto no puede repetirse dentro del mismo movimiento
        Set<Long> productosVistos = new HashSet<>();

        for (DetalleRequest item : request.detalles()) {

            if (!productosVistos.add(item.productoId())) {
                throw new ReglaNegocioException(
                        "El producto con ID " + item.productoId()
                                + " esta repetido en el movimiento"
                );
            }

            Producto producto = obtenerProducto(item.productoId());

            DetalleMovimiento detalle = new DetalleMovimiento();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            movimiento.agregarDetalle(detalle);

            aplicarStock(tipo, producto, origen, destino, item.cantidad());
        }

        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);

        return movimientoMapper.toResponse(movimientoGuardado);
    }

    // ver los movimientos, el mas reciente primero
    // solicitanteId es quien consulta: solo ve los de sus bodegas
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarTodos(Long solicitanteId) {

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.findAllByOrderByFechaDesc()
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // consultar un movimiento por su id
    @Transactional(readOnly = true)
    public MovimientoResponse buscarPorId(Long id, Long solicitanteId) {

        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un movimiento con el ID: " + id
                ));

        MovimientoResponse respuesta = movimientoMapper.toResponse(movimiento);

        // si la lista queda vacia, el movimiento no es de su bodega
        if (soloDeSusBodegas(List.of(respuesta), solicitanteId).isEmpty()) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para ver este movimiento"
            );
        }

        return respuesta;
    }

    // movimientos entre dos fechas, incluyendo los dos dias completos
    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorRangoDeFechas(
            LocalDate desde,
            LocalDate hasta,
            Long solicitanteId
    ) {

        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha inicial no puede ser posterior a la final"
            );
        }

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.findByFechaBetween(
                        desde.atStartOfDay(),        // 00:00:00 del primer dia
                        hasta.atTime(23, 59, 59)     // 23:59:59 del ultimo dia
                )
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // movimientos de un tipo
    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorTipo(TipoMovimiento tipo, Long solicitanteId) {

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.findByTipo(tipo)
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // movimientos donde una bodega es origen o destino
    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorBodega(Long bodegaId, Long solicitanteId) {

        obtenerBodega(bodegaId); // revisa que exista

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.movimientosDeBodega(bodegaId)
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // movimientos hechos por un usuario
    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorUsuario(Long usuarioId, Long solicitanteId) {

        obtenerUsuario(usuarioId); // revisa que exista

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.findByUsuarioId(usuarioId)
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // los 10 movimientos mas recientes
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarRecientes(Long solicitanteId) {

        return listarTodos(solicitanteId).stream()
                .limit(10)
                .toList();
    }

    // movimientos de un tipo entre dos fechas, incluyendo los dos dias completos
    @Transactional(readOnly = true)
    public List<MovimientoResponse> buscarPorTipoYFechas(
            TipoMovimiento tipo,
            LocalDate desde,
            LocalDate hasta,
            Long solicitanteId
    ) {

        if (tipo == null || desde == null || hasta == null) {
            throw new ReglaNegocioException(
                    "El tipo y las fechas inicial y final son obligatorios"
            );
        }

        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException(
                    "La fecha inicial no puede ser posterior a la final"
            );
        }

        List<MovimientoResponse> movimientos = movimientoMapper.toResponseList(
                movimientoRepository.findByTipoAndFechaBetween(
                        tipo,
                        desde.atStartOfDay(),        // 00:00:00 del primer dia
                        hasta.atTime(23, 59, 59)     // 23:59:59 del ultimo dia
                )
        );

        return soloDeSusBodegas(movimientos, solicitanteId);
    }

    // ---------- apoyo ----------

    // deja solo los movimientos de las bodegas del usuario
    // el administrador global ve todos
    private List<MovimientoResponse> soloDeSusBodegas(
            List<MovimientoResponse> movimientos,
            Long solicitanteId
    ) {

        if (usuarioBodegaRolRepository.existsByUsuarioIdAndRolNombreAndBodegaIsNull(solicitanteId, "ADMIN")) {
            return movimientos;
        }

        // bodegas donde trabaja el usuario
        Set<Long> susBodegas = new HashSet<>();
        for (UsuarioBodegaRol asignacion : usuarioBodegaRolRepository.findByUsuarioId(solicitanteId)) {
            if (asignacion.getBodega() != null) {
                susBodegas.add(asignacion.getBodega().getId());
            }
        }

        // la bodega entrega (origen) o recibe (destino)
        return movimientos.stream()
                .filter(m -> susBodegas.contains(m.bodegaOrigenId())
                        || susBodegas.contains(m.bodegaDestinoId()))
                .toList();
    }

    // revisa que las bodegas correspondan al tipo de movimiento
    private void validarBodegas(TipoMovimiento tipo, Long origenId, Long destinoId) {

        switch (tipo) {
            case ENTRADA -> {
                if (origenId != null) {
                    throw new ReglaNegocioException("Una entrada no lleva bodega de origen");
                }
                if (destinoId == null) {
                    throw new ReglaNegocioException("Una entrada necesita bodega de destino");
                }
            }
            case SALIDA -> {
                if (destinoId != null) {
                    throw new ReglaNegocioException("Una salida no lleva bodega de destino");
                }
                if (origenId == null) {
                    throw new ReglaNegocioException("Una salida necesita bodega de origen");
                }
            }
            case TRANSFERENCIA -> {
                if (origenId == null || destinoId == null) {
                    throw new ReglaNegocioException(
                            "Una transferencia necesita bodega de origen y de destino"
                    );
                }
                if (origenId.equals(destinoId)) {
                    throw new ReglaNegocioException(
                            "El origen y el destino no pueden ser la misma bodega"
                    );
                }
            }
        }
    }

    // sube o baja el stock segun el tipo de movimiento
    private void aplicarStock(
            TipoMovimiento tipo,
            Producto producto,
            Bodega origen,
            Bodega destino,
            Integer cantidad
    ) {
        switch (tipo) {
            case ENTRADA -> inventarioService.aumentarStock(producto, destino, cantidad);
            case SALIDA -> inventarioService.disminuirStock(producto, origen, cantidad);
            case TRANSFERENCIA -> {
                inventarioService.disminuirStock(producto, origen, cantidad);
                inventarioService.aumentarStock(producto, destino, cantidad);
            }
        }
    }

    // revisa que el usuario pueda mover productos en esa bodega
    // entrada: la bodega que recibe / salida y transferencia: la que entrega
    // el auditor no mueve productos
    private void validarPermisoSobreBodega(
            Long usuarioId,
            TipoMovimiento tipo,
            Long origenId,
            Long destinoId
    ) {

        // el administrador global puede en cualquier bodega
        if (usuarioBodegaRolRepository.existsByUsuarioIdAndRolNombreAndBodegaIsNull(usuarioId, "ADMIN")) {
            return;
        }

        Long bodegaId = tipo == TipoMovimiento.ENTRADA ? destinoId : origenId;

        boolean autorizado = List.of("ADMIN", "ENCARGADO_BODEGA", "EMPLEADO").stream()
                .anyMatch(rol -> usuarioBodegaRolRepository
                        .existsByUsuarioIdAndRolNombreAndBodegaId(usuarioId, rol, bodegaId));

        if (!autorizado) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para mover productos en esta bodega"
            );
        }
    }

    // buscar un usuario (si no existe, da error)
    private Usuario obtenerUsuario(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID: " + id
                ));
    }

    // buscar una bodega (si no existe, da error)
    private Bodega obtenerBodega(Long id) {

        return bodegaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una bodega con el ID: " + id
                ));
    }

    // buscar un producto (si no existe, da error)
    private Producto obtenerProducto(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un producto con el ID: " + id
                ));
    }
}