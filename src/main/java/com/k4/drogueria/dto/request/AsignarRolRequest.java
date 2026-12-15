package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.NotNull;

// un record es una clase corta para guardar datos
// Java le crea solo el constructor y los metodos para leerlos
// despues de creado sus datos ya no se pueden cambiar


public record AsignarRolRequest(

        // NotNull: obligatorio en ids y numeros
        @NotNull(message = "El rol es obligatorio")
        Long rolId,

        // opcional: vacio significa admin global
        Long bodegaId
) {}