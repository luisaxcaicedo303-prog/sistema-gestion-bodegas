package com.k4.drogueria.service;

import com.k4.drogueria.exception.AccesoDenegadoException;
import com.k4.drogueria.exception.RecursoNoEncontradoException;
import com.k4.drogueria.exception.ReglaNegocioException;
import com.k4.drogueria.dto.response.AuditoriaResponse;
import com.k4.drogueria.mapper.AuditoriaMapper;
import com.k4.drogueria.model.Auditoria;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.TipoOperacion;
import com.k4.drogueria.repository.AuditoriaRepository;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// contiene la logica de consulta de la auditoria
// solo consulta: nadie crea, edita ni borra auditorias desde aqui
// el admin global ve todo; el admin o auditor de una bodega ve lo de su bodega
@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;
    private final AuditoriaMapper auditoriaMapper;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository,
            UsuarioRepository usuarioRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository,
            AuditoriaMapper auditoriaMapper
    ) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
        this.auditoriaMapper = auditoriaMapper;
    }

    // consultar todas las auditorias, la mas reciente primero
    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listarTodas(Long solicitanteId) {

        List<AuditoriaResponse> todas = auditoriaMapper.toResponseList(
                auditoriaRepository.findAllByOrderByFechaDesc()
        );

        return aplicarAlcance(todas, usuariosVisibles(solicitanteId));
    }

    // consultar una auditoria por su id
    @Transactional(readOnly = true)
    public AuditoriaResponse buscarPorId(Long id, Long solicitanteId) {

        Auditoria auditoria = auditoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una auditoria con el ID: " + id
                ));

        AuditoriaResponse respuesta = auditoriaMapper.toResponse(auditoria);

        Set<Long> visibles = usuariosVisibles(solicitanteId);
        if (visibles != null && !visibles.contains(respuesta.usuarioId())) {
            throw new AccesoDenegadoException("No tienes permiso para ver esta auditoría");
        }

        return respuesta;
    }

    // filtra por usuario, por tipo de operacion o por los dos
    // si no llega ninguno, devuelve todas las de su alcance
    @Transactional(readOnly = true)
    public List<AuditoriaResponse> filtrar(Long usuarioId, TipoOperacion tipo, Long solicitanteId) {

        if (usuarioId != null && !usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException(
                    "No existe un usuario con el ID: " + usuarioId
            );
        }

        List<Auditoria> auditorias;

        if (usuarioId != null && tipo != null) {
            auditorias = auditoriaRepository.findByUsuarioIdAndTipoOperacionOrderByFechaDesc(usuarioId, tipo);
        } else if (usuarioId != null) {
            auditorias = auditoriaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
        } else if (tipo != null) {
            auditorias = auditoriaRepository.findByTipoOperacionOrderByFechaDesc(tipo);
        } else {
            auditorias = auditoriaRepository.findAllByOrderByFechaDesc();
        }

        return aplicarAlcance(
                auditoriaMapper.toResponseList(auditorias),
                usuariosVisibles(solicitanteId)
        );
    }

    // historial de un registro
    @Transactional(readOnly = true)
    public List<AuditoriaResponse> historialDeRegistro(String entidad, Long entidadId, Long solicitanteId) {

        if (entidad == null || entidad.isBlank() || entidadId == null) {
            throw new ReglaNegocioException(
                    "La entidad y su id son obligatorios"
            );
        }

        // la entidad se guarda en minuscula, como el nombre de la tabla
        List<AuditoriaResponse> historial = auditoriaMapper.toResponseList(
                auditoriaRepository.findByEntidadAndEntidadIdOrderByFechaDesc(
                        entidad.strip().toLowerCase(Locale.ROOT),
                        entidadId
                )
        );

        return aplicarAlcance(historial, usuariosVisibles(solicitanteId));
    }

    // auditorias entre dos fechas, incluyendo los dos dias completos
    @Transactional(readOnly = true)
    public List<AuditoriaResponse> buscarPorRangoDeFechas(LocalDate desde, LocalDate hasta, Long solicitanteId) {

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

        List<AuditoriaResponse> auditorias = auditoriaMapper.toResponseList(
                auditoriaRepository.findByFechaBetweenOrderByFechaDesc(
                        desde.atStartOfDay(),        // 00:00:00 del primer dia
                        hasta.atTime(23, 59, 59)     // 23:59:59 del ultimo dia
                )
        );

        return aplicarAlcance(auditorias, usuariosVisibles(solicitanteId));
    }

    // ---------- alcance ----------

    // ids de los usuarios cuyas acciones puede ver el solicitante
    // null significa "todas": es el alcance del admin global y del auditor global
    private Set<Long> usuariosVisibles(Long solicitanteId) {

        if (usuarioBodegaRolRepository.existsByUsuarioIdAndRolNombreAndBodegaIsNull(solicitanteId, "ADMIN")
                || usuarioBodegaRolRepository.existsByUsuarioIdAndRolNombreAndBodegaIsNull(solicitanteId, "AUDITOR")) {
            return null;
        }

        // bodegas donde es admin o auditor
        Set<Long> bodegaIds = new HashSet<>();
        for (UsuarioBodegaRol asignacion : usuarioBodegaRolRepository.findByUsuarioId(solicitanteId)) {
            String rol = asignacion.getRol().getNombre();
            if (asignacion.getBodega() != null && ("ADMIN".equals(rol) || "AUDITOR".equals(rol))) {
                bodegaIds.add(asignacion.getBodega().getId());
            }
        }

        // siempre ve lo que hizo el mismo, mas lo de las personas de sus bodegas
        Set<Long> visibles = new HashSet<>();
        visibles.add(solicitanteId);
        if (!bodegaIds.isEmpty()) {
            visibles.addAll(usuarioBodegaRolRepository.idsDeUsuariosEnBodegas(bodegaIds));
        }

        return visibles;
    }

    // deja solo las auditorias hechas por usuarios del alcance
    private List<AuditoriaResponse> aplicarAlcance(List<AuditoriaResponse> lista, Set<Long> visibles) {

        if (visibles == null) {
            return lista;
        }

        return lista.stream()
                .filter(auditoria -> visibles.contains(auditoria.usuarioId()))
                .toList();
    }
}