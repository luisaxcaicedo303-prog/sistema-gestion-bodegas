package com.k4.drogueria.dto.response;


import java.util.List;

// informe de resumen general en un solo JSON

public record ResumenGeneralResponse(
        List<StockBodegaResponse> stockPorBodega,
        List<ProductoMovidoResponse> productosMasMovidos
) {}