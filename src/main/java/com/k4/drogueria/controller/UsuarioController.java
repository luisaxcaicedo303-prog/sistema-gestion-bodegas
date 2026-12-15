package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.AsignarRolRequest;
import com.k4.drogueria.dto.request.CambiarEstadoUsuarioRequest;
import com.k4.drogueria.dto.request.EditarUsuarioRequest;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Recibe las peticiones de la gestion de usuarios
// el registro es publico y esta en /auth/register
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Gestion de usuarios y roles")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;

    public UsuarioController(
            UsuarioService usuarioService,
            UsuarioActual usuarioActual
    ) {
        this.usuarioService = usuarioService;
        this.usuarioActual = usuarioActual;
    }

    // GET /usuarios -> todos
    // GET /usuarios?estado=PENDIENTE -> los de un estado
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @Operation(
            summary = "Listar usuarios",
            description = "Muestra los usuarios con sus roles. Se puede filtrar por estado. Solo administradores y auditores."
    )
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(
            @RequestParam(required = false) EstadoUsuario estado
    ) {
        return ResponseEntity.ok(usuarioService.listar(estado));
    }

    // GET /usuarios/3 -> un usuario con sus roles
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @Operation(
            summary = "Ver un usuario",
            description = "Muestra un usuario con sus roles. Si no existe responde 404."
    )
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    // PUT /usuarios/3 -> editar sus datos
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Editar un usuario",
            description = "Solo el administrador global. Cambia nombre, apellido, direccion y correo. Si el correo ya existe responde 409."
    )
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> editar(
            @PathVariable Long id,
            @Valid @RequestBody EditarUsuarioRequest request
    ) {
        return ResponseEntity.ok(usuarioService.editar(id, request));
    }

    // DELETE /usuarios/3 -> eliminar (queda inactivo)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Eliminar un usuario",
            description = "Solo el administrador global. El usuario queda INACTIVO y no puede entrar, pero se conserva su historial."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id, usuarioActual.id());
        return ResponseEntity.noContent().build();
    }

    // PUT /usuarios/3/estado -> activar, inactivar o rechazar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Cambiar el estado de un usuario",
            description = "Solo el administrador global. Permite activar, inactivar o rechazar. Nadie puede cambiar su propio estado."
    )
    @PutMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoUsuarioRequest request
    ) {
        return ResponseEntity.ok(
                usuarioService.cambiarEstado(id, request, usuarioActual.id())
        );
    }

    // POST /usuarios/3/roles -> dar un rol en una bodega (o admin global)
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
    @Operation(
            summary = "Dar un rol a un usuario",
            description = "Solo el administrador global. Los roles van con una bodega. El rol ADMIN sin bodega es el administrador global."
    )
    @PostMapping("/{id}/roles")
    public ResponseEntity<UsuarioResponse> asignarRol(
            @PathVariable Long id,
            @Valid @RequestBody AsignarRolRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioService.asignarRol(id, request));
    }
}
