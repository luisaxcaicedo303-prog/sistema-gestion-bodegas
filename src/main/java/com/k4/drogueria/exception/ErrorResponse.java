package com.k4.drogueria.exception;

import java.time.LocalDateTime;
import java.util.List;

// el JSON que recibe el frontend cuando algo falla
public record ErrorResponse(
        LocalDateTime fecha,
        int estado,            // codigo HTTP: 400, 401, 404, 409, 500
        String error,          // nombre corto: "No encontrado"
        String mensaje,        // explicacion para el usuario
        String ruta,           // endpoint donde fallo
        List<String> detalles  // errores por campo (solo en validaciones)
) {}