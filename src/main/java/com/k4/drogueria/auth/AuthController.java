package com.k4.drogueria.auth;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.k4.drogueria.dto.request.LoginRequest;
import com.k4.drogueria.dto.request.RegisterRequest;
import com.k4.drogueria.dto.response.AuthResponse;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.service.AuthService;
import com.k4.drogueria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// rutas publicas: iniciar sesion y registrarse
@Tag(name = "Autenticacion", description = "Login y registro")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(
            AuthService authService,
            UsuarioService usuarioService
    ) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    // POST /auth/login
    // recibe las credenciales y devuelve el token
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthResponse respuesta = authService.iniciarSesion(request);
        return ResponseEntity.ok(respuesta);
    }

    // POST /auth/register
    // registra al usuario y crea su solicitud de acceso (queda pendiente)
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegisterRequest request
    ) {
        UsuarioResponse respuesta = usuarioService.registrar(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
