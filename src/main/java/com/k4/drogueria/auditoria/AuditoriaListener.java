package com.k4.drogueria.auditoria;

import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.enums.TipoOperacion;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.Table;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// Guarda la auditoria sola, sin llamarla desde los services
// PostLoad: guarda como estaba el registro antes
// PostPersist: se creo / PostUpdate: se cambio / PostRemove: se borro
// Si la auditoria falla, el cambio tampoco se guarda
public class AuditoriaListener {

    @PostLoad
    public void alCargar(Object entidad) {

        if (entidad instanceof EntidadAuditable auditable) {
            auditable.setEstadoAuditoria(EntidadJson.convertir(entidad));
        }
    }

    @PostPersist
    public void alInsertar(Object entidad) {

        if (!(entidad instanceof EntidadAuditable auditable)) {
            return;
        }

        String despues = EntidadJson.convertir(entidad);

        // guarda como quedo, por si se vuelve a cambiar
        auditable.setEstadoAuditoria(despues);

        registrar(TipoOperacion.INSERTAR, entidad, null, despues);
    }

    @PostUpdate
    public void alActualizar(Object entidad) {

        if (!(entidad instanceof EntidadAuditable auditable)) {
            return;
        }

        String antes = auditable.getEstadoAuditoria();
        String despues = EntidadJson.convertir(entidad);

        if (antes == null) {
            throw new IllegalStateException(
                    "No se conoce el estado anterior de " + nombreEntidad(entidad)
                            + " " + EntidadJson.idDe(entidad) + ": no se puede auditar el cambio");
        }

        auditable.setEstadoAuditoria(despues);

        // si nada cambio, no se guarda auditoria
        if (antes.equals(despues)) {
            return;
        }

        registrar(TipoOperacion.ACTUALIZAR, entidad, antes, despues);
    }

    @PostRemove
    public void alBorrar(Object entidad) {

        if (!(entidad instanceof EntidadAuditable auditable)) {
            return;
        }

        String antes = auditable.getEstadoAuditoria();

        if (antes == null) {
            antes = EntidadJson.convertir(entidad);
        }

        registrar(TipoOperacion.BORRAR, entidad, antes, null);
    }

    // ---------- apoyo ----------

    private void registrar(TipoOperacion tipo, Object entidad, String antes, String despues) {

        Object id = EntidadJson.idDe(entidad);

        AuditoriaRegistrador.insertar(
                tipo,
                responsable(tipo, entidad),
                nombreEntidad(entidad),
                ((Number) id).longValue(),
                antes,
                despues
        );
    }

    // busca quien hizo el cambio (sale del token)
    private Long responsable(TipoOperacion tipo, Object entidad) {

        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion != null && autenticacion.getDetails() instanceof Long usuarioId) {
            return usuarioId;
        }

        // si se esta registrando, el responsable es el mismo usuario nuevo
        if (tipo == TipoOperacion.INSERTAR && entidad instanceof Usuario nuevo && nuevo.getId() != null) {
            return nuevo.getId();
        }

        throw new IllegalStateException(
                "No se puede auditar " + nombreEntidad(entidad) + ": no hay un usuario autenticado");
    }

    // nombre de la tabla que cambio, por ejemplo "bodega"
    private String nombreEntidad(Object entidad) {

        for (Class<?> clase = entidad.getClass(); clase != null; clase = clase.getSuperclass()) {

            Table tabla = clase.getAnnotation(Table.class);

            if (tabla != null && !tabla.name().isBlank()) {
                return tabla.name();
            }
        }

        return entidad.getClass().getSimpleName().toLowerCase();
    }
}
