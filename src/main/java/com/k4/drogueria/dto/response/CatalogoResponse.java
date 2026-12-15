package com.k4.drogueria.dto.response;

// dato basico para llenar listas desplegables: id y nombre
public record CatalogoResponse(
        Long id,
        String nombre
) {}
