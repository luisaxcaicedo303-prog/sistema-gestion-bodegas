package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Rol que se le da a la persona aprobada
public record SolicitudAprobacionRequest(

        @NotNull(message = "Debes seleccionar un rol")
        @Positive(message = "El identificador del rol debe ser positivo")
        Long rolId

) {}
