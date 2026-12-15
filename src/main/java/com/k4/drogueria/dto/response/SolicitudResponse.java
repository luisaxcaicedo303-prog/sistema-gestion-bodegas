package com.k4.drogueria.dto.response;

import com.k4.drogueria.model.enums.EstadoSolicitud;

import java.time.LocalDateTime;
import java.util.List;

// Datos de la solicitud que recibe el frontend
public record SolicitudResponse(
        Long id,
        LocalDateTime fecha,
        EstadoSolicitud estado,
        Long solicitanteId,
        String solicitante,          // nombre y apellido juntos
        Long bodegaOrigenId,         // la bodega a la que se le pide
        String bodegaOrigen,
        Long bodegaDestinoId,        // la bodega que necesita el producto
        String bodegaDestino,
        String observacion,          // null si no hay
        Long respondidoPorId,        // null mientras este pendiente
        String respondidoPor,        // null mientras este pendiente
        LocalDateTime fechaRespuesta,// null mientras este pendiente
        Long movimientoId,           // null si no esta aprobada
        List<DetalleResponse> detalles
) {}