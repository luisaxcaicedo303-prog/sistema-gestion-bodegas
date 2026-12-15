package com.k4.drogueria.dto.response;

// una linea del movimiento: producto y sus especificaciones
public record DetalleResponse(
        Long productoId,
        String producto,
        String marca,
        String categoria,
        String presentacion,
        Integer cantidad
) {}
