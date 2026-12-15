package com.k4.drogueria.auditoria;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

// Las clases que extienden esta quedan con auditoria automatica
// Ejemplo: class Bodega extends EntidadAuditable
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
public abstract class EntidadAuditable {

    // Guarda como estaba el registro antes del cambio
    // No se guarda en la tabla
    @Transient
    private String estadoAuditoria;
}
