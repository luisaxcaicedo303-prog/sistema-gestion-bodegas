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

// Oyente de JPA (EntityListener): registra solo, sin que ningun service lo pida,
// cada INSERTAR, ACTUALIZAR y BORRAR de las entidades que extienden EntidadAuditable.
//
//   @PostLoad     -> guarda la foto "antes" del registro
//   @PostPersist  -> INSERTAR   (antes = vacio, despues = registro nuevo)
//   @PostUpdate   -> ACTUALIZAR (antes = la foto, despues = como quedo)
//   @PostRemove   -> BORRAR     (antes = la foto, despues = vacio)
//
// Si no se puede escribir la auditoria se lanza una excepcion y se deshace
// tambien el cambio: no se permite cambiar datos sin dejar rastro.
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

        // si luego se actualiza en la misma transaccion, esta sera su "antes"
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

        // Hibernate tambien avisa cuando solo cambio una lista; si los
        // valores del registro son iguales no hay nada que auditar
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

    // quien hizo el cambio: el usuario del token (el JwtFilter guarda su id)
    private Long responsable(TipoOperacion tipo, Object entidad) {

        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion != null && autenticacion.getDetails() instanceof Long usuarioId) {
            return usuarioId;
        }

        // el auto-registro es el unico cambio sin token: el responsable es el propio usuario nuevo
        if (tipo == TipoOperacion.INSERTAR && entidad instanceof Usuario nuevo && nuevo.getId() != null) {
            return nuevo.getId();
        }

        throw new IllegalStateException(
                "No se puede auditar " + nombreEntidad(entidad) + ": no hay un usuario autenticado");
    }

    // nombre de la tabla, en minuscula ("bodega", "detalle_movimiento"):
    // es el mismo texto que usa el endpoint /auditoria/registro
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
