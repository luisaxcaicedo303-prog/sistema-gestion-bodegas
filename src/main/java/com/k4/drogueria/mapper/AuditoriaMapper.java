
package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.response.AuditoriaResponse;
import com.k4.drogueria.model.Auditoria;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// Convierte Auditoria a AuditoriaResponse
// no registra ni modifica auditorias
@Component
public class AuditoriaMapper {

    // pasa de la tabla a la respuesta
    public AuditoriaResponse toResponse(Auditoria auditoria) {

        Objects.requireNonNull(auditoria, "La auditoria no puede ser nula");

        return new AuditoriaResponse(
                auditoria.getId(),
                auditoria.getTipoOperacion(),
                auditoria.getFecha(),
                auditoria.getUsuario().getId(),
                auditoria.getUsuario().getNombre() + " "
                        + auditoria.getUsuario().getApellido(),
                auditoria.getEntidad(),
                auditoria.getEntidadId(),
                auditoria.getAntes(),
                auditoria.getDespues()
        );
    }

    // lista de auditorias -> lista de respuestas
    public List<AuditoriaResponse> toResponseList(List<Auditoria> auditorias) {

        Objects.requireNonNull(auditorias, "La lista de auditorias no puede ser nula");

        return auditorias.stream()
                .map(this::toResponse)
                .toList();
    }
}

