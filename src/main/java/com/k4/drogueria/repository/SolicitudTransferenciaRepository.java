package com.k4.drogueria.repository;

import com.k4.drogueria.model.SolicitudTransferencia;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// consulta y guarda solicitudes de transferencia
public interface SolicitudTransferenciaRepository extends JpaRepository<SolicitudTransferencia, Long> {

    // Busqueda + OrderBy: solicitudes en un estado, las mas antiguas primero
    List<SolicitudTransferencia> findByEstadoOrderByFechaAsc(EstadoSolicitud estado);

    // Busqueda + And: solicitudes por responder en una bodega (a la que se le pide)
    List<SolicitudTransferencia> findByBodegaOrigenIdAndEstado(Long bodegaId, EstadoSolicitud estado);

    // Busqueda + OrderBy: solicitudes hechas por un usuario, la mas reciente primero
    List<SolicitudTransferencia> findByUsuarioSolicitanteIdOrderByFechaDesc(Long usuarioId);

    List<SolicitudTransferencia> findByBodegaOrigenIdOrBodegaDestinoIdOrderByFechaDesc(
            Long bodegaOrigenId,
            Long bodegaDestinoId
    );

    List<SolicitudTransferencia> findAllByOrderByFechaDesc();

    // Conteo: cuantas solicitudes hay en un estado, ej. pendientes (long)
    long countByEstado(EstadoSolicitud estado);
}