package com.k4.drogueria.dto.response;

import com.k4.drogueria.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

// Datos del movimiento que recibe el frontend
public record MovimientoResponse(
        Long id,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        Long usuarioId,
        String usuario,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        String observacion,
        List<DetalleResponse> detalles
) {}