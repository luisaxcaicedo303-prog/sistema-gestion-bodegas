package com.k4.drogueria.dto.response;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        String marca,
        String presentacion,
        BigDecimal precio,
        Long categoriaId,
        String categoria
) {}
