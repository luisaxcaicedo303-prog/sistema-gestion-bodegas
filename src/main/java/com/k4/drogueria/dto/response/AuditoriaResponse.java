package com.k4.drogueria.dto.response;
import com.k4.drogueria.model.enums.TipoOperacion;

import java.time.LocalDateTime;
// No hay request porque la auditoria la crea el sistema, no el usuario

public record AuditoriaResponse(
        Long id,
        TipoOperacion tipoOperacion,
        LocalDateTime fecha,
        Long usuarioId,
        String usuario,
        String entidad,        // nombre de la tabla que cambio
        Long entidadId,        // id del registro que cambio
        String antes,          // null al INSERTAR
        String despues         // null al BORRAR
) {}