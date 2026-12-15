package com.k4.drogueria.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.k4.drogueria.config.UsuarioActual;
import com.k4.drogueria.dto.request.AsignarRolRequest;
import com.k4.drogueria.dto.request.CambiarEstadoUsuarioRequest;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// recibe las peticiones HTTP de la gestion de usuarios
// el registro es publico y esta en /auth/register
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
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(
            @RequestParam(required = false) EstadoUsuario estado
    ) {
        return ResponseEntity.ok(usuarioService.listar(estado));
    }

    // GET /usuarios/3 -> un usuario con sus roles
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    // PUT /usuarios/3/estado -> activar, inactivar o rechazar
    @PreAuthorize("hasAuthority('ADMIN_GLOBAL')")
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
