package com.k4.drogueria.dto.response;

import java.math.BigDecimal;

public record BodegaResponse(
        Long id,
        String nombre,
        String direccion,
        Long ciudadId,
        String ciudad,
        String departamento,
        BigDecimal capacidad,
        Long encargadoId,   // null si no tiene encargado
        String encargado    // null si no tiene encargado
) {}
