package com.k4.drogueria.dto.response;

// Parte de AuthResponse: un rol del usuario en una bodega

public record AsignacionRolResponse(
        String rol,
        Long bodegaId,   // null si es admin global
        String bodega    // null si es admin global
) {}