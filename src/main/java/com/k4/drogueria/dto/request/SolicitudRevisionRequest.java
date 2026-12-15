package com.k4.drogueria.dto.request;

import jakarta.validation.constraints.Size;

// Motivo o comentario de la respuesta
public record SolicitudRevisionRequest(

        @Size(max = 500, message = "La observacion admite maximo 500 caracteres")
        String observacion

) {}
