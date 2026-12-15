package com.k4.drogueria.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Datos para pedir productos a otra bodega
public record SolicitudRequest(

        // NotNull: obligatorio en ids y numeros
        @NotNull(message = "La bodega a la que se le pide es obligatoria")
        Long bodegaOrigenId,

        @NotNull(message = "La bodega que necesita el producto es obligatoria")
        Long bodegaDestinoId,

        @Size(max = 200, message = "La observación admite máximo 200 caracteres")
        String observacion,

        // NotEmpty: la lista no puede ir vacia | Valid: revisa cada DetalleRequest
        @NotEmpty(message = "Debes indicar al menos un producto")
        @Valid
        List<DetalleRequest> detalles
) {}