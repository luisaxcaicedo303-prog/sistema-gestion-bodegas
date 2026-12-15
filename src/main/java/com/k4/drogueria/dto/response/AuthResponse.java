package com.k4.drogueria.dto.response;

import java.util.List;

// Respuesta del login. Lleva una lista de AsignacionRolResponse
// porque un usuario puede tener varios roles en distintas bodegas

public record AuthResponse(
        String token,    // el JWT
        String tipo,     // siempre "Bearer"
        Long usuarioId,
        String nombre,
        String apellido,
        String correo,
        List<AsignacionRolResponse> asignaciones
) {}
