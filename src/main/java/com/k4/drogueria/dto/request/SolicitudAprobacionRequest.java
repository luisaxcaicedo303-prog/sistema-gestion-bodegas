package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SolicitudAprobacionRequest(

        @NotNull(message = "Debes seleccionar un rol")
        @Positive(message = "El identificador del rol debe ser positivo")
        Long rolId

) {}
