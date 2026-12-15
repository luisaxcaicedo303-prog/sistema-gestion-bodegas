package com.k4.drogueria.dto.response;

import java.util.List;

// Lo que devuelve el login
// Trae una lista porque un usuario puede tener varios roles

public record AuthResponse(
        String token,    // el JWT
        String tipo,     // siempre "Bearer"
        Long usuarioId,
        String nombre,
        String apellido,
        String correo,
        List<AsignacionRolResponse> asignaciones
) {}
