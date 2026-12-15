package com.k4.drogueria.repository;

import com.k4.drogueria.model.Auditoria;
import com.k4.drogueria.model.enums.TipoOperacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

// consulta y guarda la auditoria de cambios
// todas las listas salen con la mas reciente primero
// EntityGraph: trae el usuario en la misma consulta
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    // OrderBy: todas, la mas reciente primero
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findAllByOrderByFechaDesc();

    // Busqueda + OrderBy: auditorias de un usuario
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    // Busqueda + OrderBy: auditorias de un tipo de operacion
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByTipoOperacionOrderByFechaDesc(TipoOperacion tipoOperacion);

    // And + OrderBy: auditorias de un usuario y un tipo de operacion
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByUsuarioIdAndTipoOperacionOrderByFechaDesc(Long usuarioId, TipoOperacion tipoOperacion);

    // And + OrderBy: historial de un registro (entidad "bodega" con id 3)
    // la entidad va en minuscula, como el nombre de la tabla
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByEntidadAndEntidadIdOrderByFechaDesc(String entidad, Long entidadId);

    // Between + OrderBy: auditorias entre dos fechas (BETWEEN)
    @EntityGraph(attributePaths = "usuario")
    List<Auditoria> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);
}