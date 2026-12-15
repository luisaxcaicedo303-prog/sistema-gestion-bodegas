package com.k4.drogueria.dto.request;

import com.k4.drogueria.model.enums.EstadoUsuario;
import jakarta.validation.constraints.NotNull;

// Nuevo estado del usuario
public record CambiarEstadoUsuarioRequest(

        // NotNull: obligatorio en enums, ids y numeros
        @NotNull(message = "El estado es obligatorio")
        EstadoUsuario estado
) {}