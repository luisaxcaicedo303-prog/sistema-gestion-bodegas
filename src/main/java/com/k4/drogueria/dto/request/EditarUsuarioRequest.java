package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que se pueden editar de un usuario
public record EditarUsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre admite maximo 60 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 60, message = "El apellido admite maximo 60 caracteres")
        String apellido,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 120, message = "La direccion admite maximo 120 caracteres")
        String direccion,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo admite maximo 100 caracteres")
        String correo

) {}
