package com.k4.drogueria.dto.response;

// respuesta con la informacion de una ciudad
public record CiudadResponse(
        Long id,
        String nombre,
        Long departamentoId,
        String departamento
) {}
