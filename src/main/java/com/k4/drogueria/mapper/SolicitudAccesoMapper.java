package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.SolicitudAccesoResponse;
import com.k4.drogueria.model.SolicitudAcceso;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class SolicitudAccesoMapper {

    // convierte una solicitud en su DTO de respuesta
    public SolicitudAccesoResponse toResponse(SolicitudAcceso solicitud) {

        Objects.requireNonNull(solicitud, "La solicitud no puede ser nula");

        return new SolicitudAccesoResponse(
                solicitud.getId(),
                solicitud.getUsuario().getId(),
                solicitud.getUsuario().getNombre(),
                solicitud.getUsuario().getCorreo(),
                solicitud.getBodega().getId(),
                solicitud.getBodega().getNombre(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud(),
                solicitud.getRevisadoPor() == null
                        ? null
                        : solicitud.getRevisadoPor().getId(),
                solicitud.getRevisadoPor() == null
                        ? null
                        : solicitud.getRevisadoPor().getNombre()
                        + " "
                        + solicitud.getRevisadoPor().getApellido(),
                solicitud.getFechaRevision(),
                solicitud.getObservacion()
        );
    }

    // convierte una lista de solicitudes en una lista de respuestas
    public List<SolicitudAccesoResponse> toResponseList(
            List<SolicitudAcceso> solicitudes
    ) {
        Objects.requireNonNull(
                solicitudes,
                "La lista de solicitudes no puede ser nula"
        );

        return solicitudes.stream()
                .map(this::toResponse)
                .toList();
    }
}
