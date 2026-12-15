package com.k4.drogueria.dto.response;

// cuanto hay de un producto en una bodega

public record InventarioResponse(
        Long productoId,
        String producto,
        Long bodegaId,
        String bodega,
        Integer cantidad
) {}
