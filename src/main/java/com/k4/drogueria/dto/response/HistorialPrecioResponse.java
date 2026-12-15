package com.k4.drogueria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// un cambio de precio de un producto
public record HistorialPrecioResponse(
        Long id,
        Long productoId,
        String producto,
        BigDecimal precioAnterior,
        BigDecimal precioNuevo,
        LocalDateTime fechaCambio,
        Long usuarioId,
        String usuario,   // quien hizo el cambio
        String motivo     // null si no lo escribio
) {}
