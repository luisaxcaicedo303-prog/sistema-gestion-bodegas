package com.k4.drogueria.mapper;

import com.k4.drogueria.dto.request.RegisterRequest;
import com.k4.drogueria.dto.response.AsignacionRolResponse;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

// Convierte entre Usuario y los datos que se reciben o se envian
// no consulta la base de datos ni cifra contrasenas
@Component
public class UsuarioMapper {

    // pasa los datos recibidos a un registro nuevo (registro)
    public Usuario toEntity(RegisterRequest request) {
        Objects.requireNonNull(request, "Los datos del usuario no pueden ser nulos");

        Usuario usuario = new Usuario();

        usuario.setNombre(request.nombre().strip());
        usuario.setApellido(request.apellido().strip());
        usuario.setDireccion(request.direccion().strip());
        usuario.setCorreo(request.correo().strip().toLowerCase());
        usuario.setContrasena(request.contrasena());

        // estado y fechaRegistro conservan los valores por defecto de Usuario

        return usuario;
    }

    // pasa de la tabla a la respuesta
    public UsuarioResponse toResponse(
            Usuario usuario,
            List<UsuarioBodegaRol> asignaciones
    ) {
        Objects.requireNonNull(usuario, "El usuario no puede ser nulo");

        List<AsignacionRolResponse> roles = asignaciones == null
                ? List.of()
                : asignaciones.stream()
                .map(this::toAsignacionResponse)
                .toList();

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getDireccion(),
                usuario.getCorreo(),
                usuario.getEstado(),
                usuario.getFechaRegistro(),
                roles
        );
    }

    // asignacion -> response de rol y bodega
    private AsignacionRolResponse toAsignacionResponse(
            UsuarioBodegaRol asignacion
    ) {
        Objects.requireNonNull(asignacion, "La asignacion no puede ser nula");

        return new AsignacionRolResponse(
                asignacion.getRol().getNombre(),
                asignacion.getBodega() == null
                        ? null
                        : asignacion.getBodega().getId(),
                asignacion.getBodega() == null
                        ? null
                        : asignacion.getBodega().getNombre()
        );
    }

    // lista de usuarios -> lista de respuestas
    public List<UsuarioResponse> toResponseList(
            List<Usuario> usuarios,
            List<List<UsuarioBodegaRol>> asignacionesPorUsuario
    ) {
        Objects.requireNonNull(usuarios, "La lista de usuarios no puede ser nula");
        Objects.requireNonNull(asignacionesPorUsuario, "Las asignaciones no pueden ser nulas");

        if (usuarios.size() != asignacionesPorUsuario.size()) {
            throw new IllegalStateException(
                    "Cada usuario debe tener su lista de asignaciones"
            );
        }

        return java.util.stream.IntStream.range(0, usuarios.size())
                .mapToObj(i -> toResponse(usuarios.get(i), asignacionesPorUsuario.get(i)))
                .toList();
    }
}
