
package com.k4.drogueria.repository;

import com.k4.drogueria.model.SolicitudAcceso;
import com.k4.drogueria.model.enums.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de las solicitudes de acceso
public interface SolicitudAccesoRepository
        extends JpaRepository<SolicitudAcceso, Long> {

    // Consultar solicitudes de un usuario
    List<SolicitudAcceso> findByUsuarioId(Long usuarioId);

    // Consultar solicitudes de una bodega
    List<SolicitudAcceso> findByBodegaId(Long bodegaId);

    // Consultar solicitudes por estado
    List<SolicitudAcceso> findByEstado(EstadoSolicitud estado);

    // Consultar solicitudes pendientes de una bodega
    List<SolicitudAcceso> findByBodegaIdAndEstado(
            Long bodegaId,
            EstadoSolicitud estado
    );
}
