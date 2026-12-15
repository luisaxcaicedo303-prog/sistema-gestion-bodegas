package com.k4.drogueria.repository;

import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.enums.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// consulta y guarda usuarios
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca por correo (login)
    Optional<Usuario> findByCorreo(String correo);

    // Dice si el correo ya esta registrado (boolean)
    boolean existsByCorreo(String correo);

    // Usuarios en un estado, los mas antiguos primero
    List<Usuario> findByEstadoOrderByFechaRegistroAsc(EstadoUsuario estado);

    // Cuantos usuarios hay en un estado, ej. pendientes (long)
    long countByEstado(EstadoUsuario estado);
}