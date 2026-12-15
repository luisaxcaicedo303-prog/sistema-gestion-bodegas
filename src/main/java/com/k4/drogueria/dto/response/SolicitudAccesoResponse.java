
package com.k4.drogueria.dto.response;

import com.k4.drogueria.model.enums.EstadoSolicitud;
import java.time.LocalDateTime;

// Datos de la solicitud de acceso que recibe el frontend
public record SolicitudAccesoResponse(
        Long id,
        Long usuarioId,
        String nombreUsuario,
        String correoUsuario,
        Long bodegaId,
        String nombreBodega,
        EstadoSolicitud estado,
        LocalDateTime fechaSolicitud,
        Long revisadoPorId,
        String nombreAdministrador,
        LocalDateTime fechaRevision,
        String observacion
) {}
