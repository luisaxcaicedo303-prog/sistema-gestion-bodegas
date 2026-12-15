package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos para guardar una ciudad
public record CiudadRequest(

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 60, message = "La ciudad admite maximo 60 caracteres")
        String nombre,

        @NotBlank(message = "El departamento es obligatorio")
        @Size(max = 60, message = "El departamento admite maximo 60 caracteres")
        String departamento

) {}
