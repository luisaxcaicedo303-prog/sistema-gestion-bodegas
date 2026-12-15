
package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.DetalleResponse;
import com.k4.drogueria.dto.response.MovimientoResponse;
import com.k4.drogueria.model.DetalleMovimiento;
import com.k4.drogueria.model.Movimiento;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// Convierte Movimiento y sus detalles en la respuesta
// no modifica existencias ni guarda movimientos
@Component
public class MovimientoMapper {

    // pasa de la tabla a la respuesta
    public MovimientoResponse toResponse(Movimiento movimiento) {

        Objects.requireNonNull(movimiento, "El movimiento no puede ser nulo");

        List<DetalleResponse> detalles = movimiento.getDetalles() == null
                ? List.of()
                : movimiento.getDetalles().stream()
                .map(this::toDetalleResponse)
                .toList();

        return new MovimientoResponse(
                movimiento.getId(),
                movimiento.getFecha(),
                movimiento.getTipo(),
                movimiento.getUsuario().getId(),
                movimiento.getUsuario().getNombre(),
                movimiento.getBodegaOrigen() == null
                        ? null
                        : movimiento.getBodegaOrigen().getId(),
                movimiento.getBodegaOrigen() == null
                        ? null
                        : movimiento.getBodegaOrigen().getNombre(),
                movimiento.getBodegaDestino() == null
                        ? null
                        : movimiento.getBodegaDestino().getId(),
                movimiento.getBodegaDestino() == null
                        ? null
                        : movimiento.getBodegaDestino().getNombre(),
                movimiento.getObservacion(),
                detalles
        );
    }

    // detalle -> response
    private DetalleResponse toDetalleResponse(DetalleMovimiento detalle) {

        Objects.requireNonNull(detalle, "El detalle no puede ser nulo");

        return new DetalleResponse(
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getProducto().getMarca(),
                detalle.getProducto().getCategoria().getNombre(),
                detalle.getProducto().getPresentacion(),
                detalle.getCantidad()
        );
    }

    // lista de movimientos -> lista de respuestas
    public List<MovimientoResponse> toResponseList(List<Movimiento> movimientos) {

        Objects.requireNonNull(movimientos, "La lista de movimientos no puede ser nula");

        return movimientos.stream()
                .map(this::toResponse)
                .toList();
    }
}
