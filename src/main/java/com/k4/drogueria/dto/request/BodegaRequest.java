package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;


// Datos para crear o editar una bodega
public record BodegaRequest(

        // NotBlank: nombres en formularios | Size: tamaño del texto

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite máximo 80 caracteres")
        String nombre,


        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 120, message = "La dirección admite máximo 120 caracteres")
        String direccion,

        // NotNull: obligatorio en ids y numeros
        @NotNull(message = "La ciudad es obligatoria")
        Long ciudadId,

        // Min: valor minimo
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser mayor a 0")
        @Digits(integer = 9, fraction = 0, message = "La capacidad debe ser un número entero de máximo 9 cifras")
        BigDecimal capacidad,

        // opcional: puede ser null
        Long encargadoId
) {}