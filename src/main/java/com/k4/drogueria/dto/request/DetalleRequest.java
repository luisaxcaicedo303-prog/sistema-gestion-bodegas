package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Un producto y su cantidad
public record DetalleRequest(

        // NotNull: obligatorio en ids y numeros
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        // minimo 1 unidad
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        Integer cantidad
) {}
