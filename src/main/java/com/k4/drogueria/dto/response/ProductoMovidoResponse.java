package com.k4.drogueria.dto.response;

// reporte: cuanto se ha movido un producto
public record ProductoMovidoResponse(
        Long productoId,
        String producto,
        Long totalMovido
) {}