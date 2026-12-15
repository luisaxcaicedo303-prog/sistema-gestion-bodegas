package com.k4.drogueria.dto.response;


// reporte: stock total de una bodega

public record StockBodegaResponse(
        Long bodegaId,
        String bodega,
        Long stockTotal
) {}