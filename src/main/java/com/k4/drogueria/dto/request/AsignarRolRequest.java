package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.NotNull;

// Un record es una clase corta que solo guarda datos


public record AsignarRolRequest(

        // NotNull: obligatorio en ids y numeros
        @NotNull(message = "El rol es obligatorio")
        Long rolId,

        // opcional: vacio significa admin global
        Long bodegaId
) {}