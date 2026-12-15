package com.k4.drogueria.dto.request;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(

        // NotBlank: nombres en formularios  obligatorio | Size: tamaño maximo

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre admite máximo 120 caracteres")
        String nombre,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 100, message = "La marca admite máximo 100 caracteres")
        String marca,

        // NotNull: obligatorio en ids y números
        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotBlank(message = "La presentación es obligatoria")
        @Size(max = 100, message = "La presentación admite máximo 100 caracteres")
        String presentacion,

        // PositiveOrZero: 0 o más | Digits: 8 enteros y 2 decimales, como decimal(10,2)
        @NotNull(message = "El precio es obligatorio")
        @PositiveOrZero(message = "El precio no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 enteros y 2 decimales")
        BigDecimal precio,

        // opcional: solo se usa si cambia el precio
        @Size(max = 200, message = "El motivo admite máximo 200 caracteres")
        String motivo
) {}