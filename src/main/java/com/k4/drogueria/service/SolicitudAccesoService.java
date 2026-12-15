package com.k4.drogueria.service;

import com.k4.drogueria.model.Bodega;
import com.k4.drogueria.exception.AccesoDenegadoException;
import com.k4.drogueria.exception.ConflictoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.dto.request.SolicitudAprobacionRequest;
import com.k4.drogueria.dto.request.SolicitudRevisionRequest;
import com.k4.drogueria.dto.response.SolicitudAccesoResponse;
import com.k4.drogueria.mapper.SolicitudAccesoMapper;
import com.k4.drogueria.model.Rol;
import com.k4.drogueria.model.SolicitudAcceso;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.repository.RolRepository;
import com.k4.drogueria.repository.SolicitudAccesoRepository;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Reglas de aprobacion y rechazo de solicitudes de acceso
@Service
public class SolicitudAccesoService {

    private final SolicitudAccesoRepository solicitudRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudAccesoMapper solicitudMapper;

    public SolicitudAccesoService(
            SolicitudAccesoRepository solicitudRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository,
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            SolicitudAccesoMapper solicitudMapper
    ) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitudMapper = solicitudMapper;
    }

    // consultar solicitudes pendientes de una bodega
    @Transactional(readOnly = true)
    public List<SolicitudAccesoResponse> listarPendientesDeBodega(
            Long bodegaId,
            Long administradorId
    ) {
        validarAdministradorDeBodega(administradorId, bodegaId);

        List<SolicitudAcceso> solicitudes =
                solicitudRepository.findByBodegaIdAndEstado(
                        bodegaId,
                        EstadoSolicitud.PENDIENTE
                );

        return solicitudMapper.toResponseList(solicitudes);
    }

    // consultar todas las solicitudes pendientes (solo admin global)
    @Transactional(readOnly = true)
    public List<SolicitudAccesoResponse> listarTodasPendientes(
            Long administradorId
    ) {
        validarAdminGlobal(administradorId);

        List<SolicitudAcceso> solicitudes =
                solicitudRepository.findByEstado(EstadoSolicitud.PENDIENTE);

        return solicitudMapper.toResponseList(solicitudes);
    }

    // aprobar una solicitud y asignar el rol seleccionado
    @Transactional
    public SolicitudAccesoResponse aprobar(
            Long solicitudId,
            Long administradorId,
            SolicitudAprobacionRequest request
    ) {
        SolicitudAcceso solicitud = buscarSolicitudPendiente(solicitudId);

        Long bodegaId = solicitud.getBodega().getId();

        boolean esAdminGlobal = esAdminGlobal(administradorId);

        if (!esAdminGlobal && !esAdminDeBodega(administradorId, bodegaId)) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para aprobar esta solicitud"
            );
        }

        // buscar el rol seleccionado por el administrador
        Rol rol = rolRepository.findById(request.rolId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el rol seleccionado"
                ));

        // solo el admin global puede asignar el rol ADMIN
        if ("ADMIN".equals(rol.getNombre()) && !esAdminGlobal) {
            throw new AccesoDenegadoException(
                    "Solo el administrador global puede asignar el rol ADMIN"
            );
        }

        Usuario usuario = solicitud.getUsuario();

        // evitar asignaciones duplicadas
        boolean yaTieneRol =
                usuarioBodegaRolRepository
                        .existsByUsuarioIdAndRolNombreAndBodegaId(
                                usuario.getId(),
                                rol.getNombre(),
                                bodegaId
                        );

        if (yaTieneRol) {
            throw new ConflictoException(
                    "El usuario ya tiene ese rol en esta bodega"
            );
        }

        // crear la asignacion del usuario en la bodega solicitada
        UsuarioBodegaRol asignacion = new UsuarioBodegaRol();
        asignacion.setUsuario(usuario);
        asignacion.setRol(rol);
        asignacion.setBodega(solicitud.getBodega());

        usuarioBodegaRolRepository.save(asignacion);

        // si es encargado y la bodega no tiene uno, queda como encargado
        // (el cambio se guarda solo al terminar el metodo)
        Bodega bodega = solicitud.getBodega();
        if ("ENCARGADO_BODEGA".equals(rol.getNombre()) && bodega.getEncargado() == null) {
            bodega.setEncargado(usuario);
        }

        // actualizar el estado del usuario
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(usuario);

        // actualizar la solicitud
        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setRevisadoPor(buscarAdministrador(administradorId));
        solicitud.setFechaRevision(LocalDateTime.now());

        SolicitudAcceso guardada = solicitudRepository.save(solicitud);

        return solicitudMapper.toResponse(guardada);
    }

    // rechazar una solicitud
    @Transactional
    public SolicitudAccesoResponse rechazar(
            Long solicitudId,
            Long administradorId,
            SolicitudRevisionRequest request
    ) {
        SolicitudAcceso solicitud = buscarSolicitudPendiente(solicitudId);

        Long bodegaId = solicitud.getBodega().getId();

        validarAdministradorDeBodega(administradorId, bodegaId);

        Usuario usuario = solicitud.getUsuario();

        // actualizar el estado del usuario
        usuario.setEstado(EstadoUsuario.RECHAZADO);
        usuarioRepository.save(usuario);

        // registrar el rechazo
        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setRevisadoPor(buscarAdministrador(administradorId));
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setObservacion(
                request == null ? null : request.observacion()
        );

        SolicitudAcceso guardada = solicitudRepository.save(solicitud);

        return solicitudMapper.toResponse(guardada);
    }

    // buscar una solicitud que aun este pendiente
    private SolicitudAcceso buscarSolicitudPendiente(Long solicitudId) {
        SolicitudAcceso solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la solicitud"
                ));

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoException(
                    "La solicitud ya fue revisada"
            );
        }

        return solicitud;
    }

    // comprobar si el usuario es administrador global
    private boolean esAdminGlobal(Long usuarioId) {
        return usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaIsNull(
                        usuarioId,
                        "ADMIN"
                );
    }

    // comprobar si el usuario es administrador de una bodega
    private boolean esAdminDeBodega(Long usuarioId, Long bodegaId) {
        return usuarioBodegaRolRepository
                .existsByUsuarioIdAndRolNombreAndBodegaId(
                        usuarioId,
                        "ADMIN",
                        bodegaId
                );
    }

    // validar que el administrador tenga acceso a la bodega
    private void validarAdministradorDeBodega(
            Long administradorId,
            Long bodegaId
    ) {
        if (!esAdminGlobal(administradorId)
                && !esAdminDeBodega(administradorId, bodegaId)) {
            throw new AccesoDenegadoException(
                    "No tienes permiso para gestionar solicitudes de esta bodega"
            );
        }
    }

    // validar que sea administrador global
    private void validarAdminGlobal(Long administradorId) {
        if (!esAdminGlobal(administradorId)) {
            throw new AccesoDenegadoException(
                    "Solo el administrador global puede consultar todas las solicitudes"
            );
        }
    }

    // buscar el administrador que esta realizando la revision
    private Usuario buscarAdministrador(Long administradorId) {
        return usuarioRepository.findById(administradorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el administrador"
                ));
    }
}

