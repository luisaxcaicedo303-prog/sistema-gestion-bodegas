package com.k4.drogueria.dto.response;

import com.k4.drogueria.model.enums.EstadoUsuario;

import java.time.LocalDateTime;
import java.util.List;

public record UsuarioResponse(
        Long id,
        String nombre,
        String apellido,
        String direccion,
        String correo,
        EstadoUsuario estado,
        LocalDateTime fechaRegistro,
        // lista de AsignacionRolResponse: vacia si aun no tiene rol
        List<AsignacionRolResponse> asignaciones
) {}