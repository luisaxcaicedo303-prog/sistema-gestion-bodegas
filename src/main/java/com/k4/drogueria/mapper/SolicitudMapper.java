package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.DetalleResponse;
import com.k4.drogueria.dto.response.SolicitudResponse;
import com.k4.drogueria.model.DetalleSolicitud;
import com.k4.drogueria.model.Producto;
import com.k4.drogueria.model.SolicitudTransferencia;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// Convierte SolicitudTransferencia y sus detalles en la respuesta
// no aprueba solicitudes ni modifica existencias
@Component
public class SolicitudMapper {

    // pasa de la tabla a la respuesta
    public SolicitudResponse toResponse(SolicitudTransferencia solicitud) {

        Objects.requireNonNull(solicitud, "La solicitud no puede ser nula");

        List<DetalleResponse> detalles = solicitud.getDetalles() == null
                ? List.of()
                : solicitud.getDetalles().stream()
                .map(this::toDetalleResponse)
                .toList();

        return new SolicitudResponse(
                solicitud.getId(),
                solicitud.getFecha(),
                solicitud.getEstado(),
                solicitud.getUsuarioSolicitante().getId(),
                solicitud.getUsuarioSolicitante().getNombre() + " "
                        + solicitud.getUsuarioSolicitante().getApellido(),
                solicitud.getBodegaOrigen().getId(),
                solicitud.getBodegaOrigen().getNombre(),
                solicitud.getBodegaDestino().getId(),
                solicitud.getBodegaDestino().getNombre(),
                solicitud.getObservacion(),
                solicitud.getUsuarioRespuesta() == null
                        ? null
                        : solicitud.getUsuarioRespuesta().getId(),
                solicitud.getUsuarioRespuesta() == null
                        ? null
                        : solicitud.getUsuarioRespuesta().getNombre() + " "
                        + solicitud.getUsuarioRespuesta().getApellido(),
                solicitud.getFechaRespuesta(),
                solicitud.getMovimiento() == null
                        ? null
                        : solicitud.getMovimiento().getId(),
                detalles
        );
    }


    private DetalleResponse toDetalleResponse(DetalleSolicitud detalle) {
        Objects.requireNonNull(detalle, "El detalle no puede ser nulo");

        Producto producto = Objects.requireNonNull(
                detalle.getProducto(),
                "El producto del detalle no puede ser nulo"
        );

        return new DetalleResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getMarca(),
                producto.getCategoria().getNombre(),
                producto.getPresentacion(),
                detalle.getCantidad()
        );
    }

    // lista de solicitudes -> lista de respuestas
    public List<SolicitudResponse> toResponseList(
            List<SolicitudTransferencia> solicitudes
    ) {
        Objects.requireNonNull(solicitudes, "La lista de solicitudes no puede ser nula");

        return solicitudes.stream()
                .map(this::toResponse)
                .toList();
    }
}
