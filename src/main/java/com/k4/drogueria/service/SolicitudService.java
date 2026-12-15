package com.k4.drogueria.service;

import com.k4.drogueria.exception.AccesoDenegadoException;
import com.k4.drogueria.exception.ConflictoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.request.DetalleRequest;
import com.k4.drogueria.dto.request.MovimientoRequest;
import com.k4.drogueria.dto.request.SolicitudRequest;
import com.k4.drogueria.dto.request.SolicitudRevisionRequest;
import com.k4.drogueria.dto.response.MovimientoResponse;
import com.k4.drogueria.dto.response.SolicitudResponse;
import com.k4.drogueria.mapper.SolicitudMapper;
import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.model.DetalleSolicitud;
import com.k4.drogueria.model.Movimiento;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.model.SolicitudTransferencia;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.model.enums.TipoMovimiento;
import com.k4.drogueria.repository.BodegaRepository;
import com.k4.drogueria.repository.MovimientoRepository;
import com.k4.drogueria.repository.ProductoRepository;
import com.k4.drogueria.repository.SolicitudTransferenciaRepository;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// contiene la logica de las solicitudes de transferencia entre bodegas
@Service
public class SolicitudService {

    private final SolicitudTransferenciaRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;
    private final MovimientoRepository movimientoRepository;
    private final SolicitudMapper solicitudMapper;
    private final MovimientoService movimientoService;

    public SolicitudService(
            SolicitudTransferenciaRepository solicitudRepository,
            UsuarioRepository usuarioRepository,
            BodegaRepository bodegaRepository,
            ProductoRepository productoRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository,
            MovimientoRepository movimientoRepository,
            SolicitudMapper solicitudMapper,
            MovimientoService movimientoService
    ) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.productoRepository = productoRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
        this.movimientoRepository = movimientoRepository;
        this.solicitudMapper = solicitudMapper;
        this.movimientoService = movimientoService;
    }

    // crear una solicitud de transferencia entre bodegas
    @Transactional
    public SolicitudResponse crear(SolicitudRequest request, Long usuarioId) {

        Usuario usuario = obtenerUsuarioActivo(usuarioId);

        if (request == null) {
            throw new ReglaNegocioException("La solicitud es obligatoria");
        }

        Bodega bodegaOrigen = obtenerBodega(request.bodegaOrigenId());
        Bodega bodegaDestino = obtenerBodega(request.bodegaDestinoId());

        if (bodegaOrigen.getId().equals(bodegaDestino.getId())) {
            throw new ReglaNegocioException(
                    "La bodega de origen y destino no pueden ser iguales"
            );
        }

        // quien solicita pertenece a la bodega que necesita los productos
        validarPermisoParaCrear(usuarioId, bodegaDestino.getId());

        if (request.detalles() == null || request.detalles().isEmpty()) {
            throw new ReglaNegocioException(
                    "Debes indicar al menos un producto"
            );
        }

        Set<Long> productosRegistrados = new HashSet<>();
        List<DetalleSolicitud> detalles = new ArrayList<>();

        for (DetalleRequest detalleRequest : request.detalles()) {

            if (detalleRequest == null
                    || detalleRequest.productoId() == null
                    || detalleRequest.cantidad() == null
                    || detalleRequest.cantidad() <= 0) {

                throw new ReglaNegocioException(
                        "Cada detalle debe tener un producto y una cantidad mayor a cero"
                );
            }

            if (!productosRegistrados.add(detalleRequest.productoId())) {
                throw new ReglaNegocioException(
                        "No puedes repetir un producto en la misma solicitud"
                );
            }

            Producto producto = productoRepository.findById(
                    detalleRequest.productoId()
            ).orElseThrow(() -> new RecursoNoEncontradoException(
                    "No existe el producto con ID: "
                            + detalleRequest.productoId()
            ));

            DetalleSolicitud detalle = new DetalleSolicitud();
            detalle.setProducto(producto);
            detalle.setCantidad(detalleRequest.cantidad());

            detalles.add(detalle);
        }

        SolicitudTransferencia solicitud = new SolicitudTransferencia();

        solicitud.setFecha(LocalDateTime.now());
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setUsuarioSolicitante(usuario);
        solicitud.setBodegaOrigen(bodegaOrigen);
        solicitud.setBodegaDestino(bodegaDestino);
        solicitud.setObservacion(normalizarTexto(request.observacion()));

        for (DetalleSolicitud detalle : detalles) {
            solicitud.agregarDetalle(detalle);
        }

        SolicitudTransferencia guardada = solicitudRepository.save(solicitud);

        return solicitudMapper.toResponse(guardada);
    }

    // consultar las solicitudes relacionadas con una bodega
    // incluye las recibidas y las enviadas
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarPorBodega(
            Long bodegaId,
            Long usuarioId
    ) {

        obtenerBodega(bodegaId);
        obtenerUsuarioActivo(usuarioId);

        if (!esAdministradorGlobal(usuarioId)
                && !puedeConsultarBodega(usuarioId, bodegaId)) {

            throw new AccesoDenegadoException(
                    "No tienes permiso para consultar las solicitudes de esta bodega"
            );
        }

        return solicitudMapper.toResponseList(
                solicitudRepository
                        .findByBodegaOrigenIdOrBodegaDestinoIdOrderByFechaDesc(
                                bodegaId,
                                bodegaId
                        )
        );
    }

    // consultar todas las solicitudes del sistema
    // solamente el administrador global puede hacerlo
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarTodas(Long usuarioId) {

        obtenerUsuarioActivo(usuarioId);
        validarAdministradorGlobal(usuarioId);

        return solicitudMapper.toResponseList(
                solicitudRepository.findAllByOrderByFechaDesc()
        );
    }

    // solicitudes en un estado, las mas antiguas primero (solo el admin global)
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarPorEstado(Long usuarioId, EstadoSolicitud estado) {

        obtenerUsuarioActivo(usuarioId);
        validarAdministradorGlobal(usuarioId);

        return solicitudMapper.toResponseList(
                solicitudRepository.findByEstadoOrderByFechaAsc(estado)
        );
    }

    // consultar las solicitudes pendientes que recibe una bodega
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarPendientesPorBodega(
            Long bodegaId,
            Long usuarioId
    ) {

        obtenerBodega(bodegaId);
        obtenerUsuarioActivo(usuarioId);
        validarPermisoParaGestionar(usuarioId, bodegaId);

        return solicitudMapper.toResponseList(
                solicitudRepository.findByBodegaOrigenIdAndEstado(
                        bodegaId,
                        EstadoSolicitud.PENDIENTE
                )
        );
    }

    // consultar las solicitudes creadas por un usuario
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarMisSolicitudes(Long usuarioId) {

        obtenerUsuarioActivo(usuarioId);

        return solicitudMapper.toResponseList(
                solicitudRepository
                        .findByUsuarioSolicitanteIdOrderByFechaDesc(usuarioId)
        );
    }

    // aprobar una solicitud y generar el movimiento de transferencia
    @Transactional
    public SolicitudResponse aprobar(
            Long solicitudId,
            SolicitudRevisionRequest request,
            Long usuarioId
    ) {

        Usuario usuarioRespuesta = obtenerUsuarioActivo(usuarioId);
        SolicitudTransferencia solicitud = obtenerSolicitud(solicitudId);

        validarSolicitudPendiente(solicitud);

        // solamente se puede aprobar desde la bodega que debe entregar
        validarPermisoParaGestionar(
                usuarioId,
                solicitud.getBodegaOrigen().getId()
        );

        List<DetalleRequest> detallesMovimiento = solicitud.getDetalles()
                .stream()
                .map(detalle -> new DetalleRequest(
                        detalle.getProducto().getId(),
                        detalle.getCantidad()
                ))
                .toList();

        MovimientoRequest movimientoRequest = new MovimientoRequest(
                TipoMovimiento.TRANSFERENCIA,
                solicitud.getBodegaOrigen().getId(),
                solicitud.getBodegaDestino().getId(),
                solicitud.getObservacion(),
                detallesMovimiento
        );

        // MovimientoService se encarga de validar y actualizar las existencias
        MovimientoResponse movimientoResponse =
                movimientoService.registrar(movimientoRequest, usuarioId);

        // recuperar el movimiento generado para asociarlo a la solicitud
        Movimiento movimiento = movimientoRepository.findById(
                movimientoResponse.id()
        ).orElseThrow(() -> new IllegalStateException(
                "No se encontro el movimiento generado"
        ));

        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setUsuarioRespuesta(usuarioRespuesta);
        solicitud.setFechaRespuesta(LocalDateTime.now());
        solicitud.setMovimiento(movimiento);

        if (request != null) {
            actualizarObservacion(solicitud, request.observacion());
        }

        SolicitudTransferencia guardada = solicitudRepository.save(solicitud);

        return solicitudMapper.toResponse(guardada);
    }

    // rechazar una solicitud sin modificar el inventario
    @Transactional
    public SolicitudResponse rechazar(
            Long solicitudId,
            SolicitudRevisionRequest request,
            Long usuarioId
    ) {

        Usuario usuarioRespuesta = obtenerUsuarioActivo(usuarioId);
        SolicitudTransferencia solicitud = obtenerSolicitud(solicitudId);

        validarSolicitudPendiente(solicitud);

        validarPermisoParaGestionar(
                usuarioId,
                solicitud.getBodegaOrigen().getId()
        );

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setUsuarioRespuesta(usuarioRespuesta);
        solicitud.setFechaRespuesta(LocalDateTime.now());

        if (request != null) {
            actualizarObservacion(solicitud, request.observacion());
        }

        SolicitudTransferencia guardada = solicitudRepository.save(solicitud);

        return solicitudMapper.toResponse(guardada);
    }

    // verificar que el usuario exista y este activo
    private Usuario obtenerUsuarioActivo(Long usuarioId) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new ReglaNegocioException("El usuario no es valido");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con ID: " + usuarioId
                ));

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new AccesoDenegadoException(
                    "El usuario no se encuentra activo"
            );
        }

        return usuario;
    }

    // buscar una bodega por su identificador
    private Bodega obtenerBodega(Long bodegaId) {

        if (bodegaId == null || bodegaId <= 0) {
            throw new ReglaNegocioException("El ID de la bodega no es valido");
        }

        return bodegaRepository.findById(bodegaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la bodega con ID: " + bodegaId
                ));
    }

    // buscar una solicitud por su identificador
    private SolicitudTransferencia obtenerSolicitud(Long solicitudId) {

        if (solicitudId == null || solicitudId <= 0) {
            throw new ReglaNegocioException(
                    "El ID de la solicitud no es valido"
            );
        }

        return solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la solicitud con ID: " + solicitudId
                ));
    }

    // validar que la solicitud siga pendiente
    private void validarSolicitudPendiente(SolicitudTransferencia solicitud) {

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoException(
                    "Esta solicitud ya fue respondida"
            );
        }
    }

    // validar permisos para crear solicitudes
    private void validarPermisoParaCrear(Long usuarioId, Long bodegaId) {

        if (esAdministradorGlobal(usuarioId)) {
            return;
        }

        boolean esAdministrador = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ADMIN", bodegaId
                );

        boolean esEncargado = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ENCARGADO_BODEGA", bodegaId
                );

        boolean esEmpleado = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "EMPLEADO", bodegaId
                );

        if (!esAdministrador && !esEncargado && !esEmpleado) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para crear solicitudes desde esta bodega"
            );
        }
    }

    // validar permisos para aprobar o rechazar solicitudes
    private void validarPermisoParaGestionar(
            Long usuarioId,
            Long bodegaId
    ) {

        if (esAdministradorGlobal(usuarioId)) {
            return;
        }

        boolean esAdministrador = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ADMIN", bodegaId
                );

        boolean esEncargado = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ENCARGADO_BODEGA", bodegaId
                );

        if (!esAdministrador && !esEncargado) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para gestionar solicitudes de esta bodega"
            );
        }
    }

    // validar permisos de consulta de una bodega
    private boolean puedeConsultarBodega(Long usuarioId, Long bodegaId) {

        boolean esAdministrador = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ADMIN", bodegaId
                );

        boolean esEncargado = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "ENCARGADO_BODEGA", bodegaId
                );

        boolean esAuditor = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "AUDITOR", bodegaId
                );

        boolean esEmpleado = usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId, "EMPLEADO", bodegaId
                );

        return esAdministrador || esEncargado || esAuditor || esEmpleado;
    }

    // verificar si el usuario es administrador global
    private boolean esAdministradorGlobal(Long usuarioId) {

        return usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaIsNull(
                        usuarioId, "ADMIN"
                );
    }

    // validar que solamente el administrador global consulte todo
    private void validarAdministradorGlobal(Long usuarioId) {

        if (!esAdministradorGlobal(usuarioId)) {
            throw new AccesoDenegadoException(
                    "Solo el administrador global puede consultar todas las solicitudes"
            );
        }
    }

    // agregar la observacion de respuesta sin perder la observacion original
    private void actualizarObservacion(
            SolicitudTransferencia solicitud,
            String observacionRespuesta
    ) {

        if (observacionRespuesta == null || observacionRespuesta.isBlank()) {
            return;
        }

        String observacionActual = solicitud.getObservacion();

        String nuevaObservacion;

        if (observacionActual == null || observacionActual.isBlank()) {
            nuevaObservacion = "Respuesta: " + observacionRespuesta.strip();
        } else {
            nuevaObservacion = observacionActual.strip()
                    + " | Respuesta: "
                    + observacionRespuesta.strip();
        }

        // la columna observacion admite maximo 700 caracteres
        if (nuevaObservacion.length() > 700) {
            nuevaObservacion = nuevaObservacion.substring(0, 700);
        }

        solicitud.setObservacion(nuevaObservacion);
    }

    // limpiar textos opcionales
    private String normalizarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.strip();
    }
}
