package com.k4.drogueria.auditoria;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

// Toda entidad que extienda esta clase queda auditada automaticamente:
// el listener se hereda, asi que no hay que anotar cada entidad.
//
//   class Bodega extends EntidadAuditable { ... }
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
public abstract class EntidadAuditable {

    // Foto (en JSON) de como estaba el registro cuando se cargo de la base.
    // No es una columna: sirve para saber "como estaba antes" al actualizar o borrar.
    @Transient
    private String estadoAuditoria;
}
