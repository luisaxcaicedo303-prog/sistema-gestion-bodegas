
package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Datos del formulario de registro
public record RegisterRequest(


        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre admite maximo 60 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 60, message = "El apellido admite maximo 60 caracteres")
        String apellido,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 120, message = "La direccion admite maximo 120 caracteres")
        String direccion,

        // Correo electronico
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo admite maximo 100 caracteres")
        String correo,

        // Contrasena
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 12,
                message = "La contrasena debe tener entre 8 y 12 caracteres")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+$",
                message = "La contrasena debe tener una mayuscula, un numero y un caracter especial"
        )
        String contrasena,

        // Bodega seleccionada por el usuario
        @NotNull(message = "Debes seleccionar una bodega")
        @Positive(message = "El identificador de la bodega debe ser positivo")
        Long bodegaId

) {}
