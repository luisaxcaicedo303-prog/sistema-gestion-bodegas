package com.k4.drogueria.repository;

import com.k4.drogueria.model.Auditoria;
import com.k4.drogueria.model.enums.TipoOperacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

// Consultas de la auditoria, la mas reciente primero
// EntityGraph: trae el usuario en la misma consulta
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    // Todas, la mas reciente primero
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findAllByOrderByFechaDesc();

    // Auditorias de un usuario
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    // Auditorias de un tipo de operacion
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByTipoOperacionOrderByFechaDesc(TipoOperacion tipoOperacion);

    // Auditorias de un usuario y un tipo de operacion
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByUsuarioIdAndTipoOperacionOrderByFechaDesc(Long usuarioId, TipoOperacion tipoOperacion);

    // Historial de un registro (entidad "bodega" con id 3)
    // la entidad va en minuscula, como el nombre de la tabla
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByEntidadAndEntidadIdOrderByFechaDesc(String entidad, Long entidadId);

    // Auditorias entre dos fechas (BETWEEN)
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);
}