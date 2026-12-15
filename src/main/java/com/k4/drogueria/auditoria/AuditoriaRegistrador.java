package com.k4.drogueria.auditoria;

import com.k4.drogueria.model.enums.TipoOperacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;

// Escribe la fila en la tabla auditoria.
//
// Por que JDBC y no un repository:
//  - el listener corre en pleno flush de Hibernate y ahi no se debe guardar otra
//    entidad con JPA.
//  - JdbcTemplate usa LA MISMA conexion y transaccion del cambio auditado:
//    si el movimiento hace rollback, su auditoria tambien. Nunca queda una
//    auditoria de algo que no ocurrio.
//
// El listener lo crea Hibernate (no Spring), por eso se llega aqui por un metodo
// estatico que usa el JdbcTemplate armado cuando Spring crea este componente.
@Component
public class AuditoriaRegistrador {

    private static final String SQL = """
            insert into auditoria
              (tipo_operacion, fecha, usuario_id, entidad, entidad_id, antes, despues)
            values (?, ?, ?, ?, ?, cast(? as json), cast(? as json))
            """;

    private static volatile JdbcTemplate jdbc;

    public AuditoriaRegistrador(DataSource dataSource) {
        jdbc = new JdbcTemplate(dataSource);
    }

    static void insertar(
            TipoOperacion tipo,
            Long usuarioId,
            String entidad,
            Long entidadId,
            String antes,
            String despues
    ) {
        JdbcTemplate plantilla = jdbc;

        if (plantilla == null) {
            throw new IllegalStateException(
                    "La auditoria aun no esta lista: Spring no ha creado AuditoriaRegistrador");
        }

        plantilla.update(
                SQL,
                tipo.name(),
                Timestamp.valueOf(LocalDateTime.now()),
                usuarioId,
                entidad,
                entidadId,
                antes,
                despues
        );
    }
}
