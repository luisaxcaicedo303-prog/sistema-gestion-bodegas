package com.k4.drogueria.repository;

import com.k4.drogueria.model.UsuarioBodegaRol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;

import java.util.List;

// consulta y guarda que rol tiene cada usuario en cada bodega
public interface UsuarioBodegaRolRepository extends JpaRepository<UsuarioBodegaRol, Long> {

    // Busqueda: todos los roles de un usuario (para el login)
    // EntityGraph permite traer tambien los datos relacionados en una consulta.
    // En este caso, trae la informacion del rol de cada usuario
    @EntityGraph(attributePaths = {"rol"})
    List<UsuarioBodegaRol> findByUsuarioId(Long usuarioId);

    // Existencia: el usuario tiene ese rol en esa bodega (boolean)
    boolean existsByUsuarioIdAndRolNombreAndBodegaId(Long usuarioId, String rolNombre, Long bodegaId);

    // Existencia + IsNull: el usuario tiene ese rol global (boolean)
    boolean existsByUsuarioIdAndRolNombreAndBodegaIsNull(Long usuarioId, String rolNombre);

    // ids de los usuarios que tienen algun rol en esas bodegas
    @Query("select distinct a.usuario.id from UsuarioBodegaRol a where a.bodega.id in :bodegaIds")
    List<Long> idsDeUsuariosEnBodegas(@Param("bodegaIds") Collection<Long> bodegaIds);
}