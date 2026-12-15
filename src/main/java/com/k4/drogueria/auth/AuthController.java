
package com.k4.drogueria.auth;

import com.k4.drogueria.dto.request.LoginRequest;
import com.k4.drogueria.dto.request.RegisterRequest;
import com.k4.drogueria.dto.response.AuthResponse;
import com.k4.drogueria.dto.response.UsuarioResponse;
import com.k4.drogueria.exception.ErrorResponse;
import com.k4.drogueria.service.AuthService;
import com.k4.drogueria.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Login y registro. No piden token
@Tag(
        name = "Autenticacion",
        description = "Operaciones publicas de inicio de sesion y registro de usuarios"
)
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

    // POST /auth/login: entra al sistema y recibe el token
    @Operation(
            summary = "Iniciar sesion y obtener token JWT",
            description = "Valida el correo y la contrasena del usuario. "
                    + "Si las credenciales son correctas y la cuenta esta activa, "
                    + "devuelve un token JWT y las asignaciones de roles y bodegas. "
                    + "No requiere autenticacion previa."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Inicio de sesion exitoso. Se devuelve el token JWT y los datos del usuario.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos enviados no cumplen las validaciones requeridas.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Correo o contrasena incorrectos.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "El usuario existe, pero su cuenta no se encuentra activa.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno al procesar el inicio de sesion.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthResponse respuesta = authService.iniciarSesion(request);
        return ResponseEntity.ok(respuesta);
    }

    // POST /auth/register: crea la cuenta y queda pendiente de aprobacion
    @Operation(
            summary = "Registrar usuario y crear solicitud de acceso",
            description = "Registra un nuevo usuario, valida que el correo no este "
                    + "registrado y comprueba que la bodega seleccionada exista. "
                    + "Tambien crea una solicitud de acceso pendiente de aprobacion. "
                    + "No requiere autenticacion previa."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario registrado y solicitud de acceso creada correctamente.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos enviados no cumplen las validaciones requeridas.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "La bodega seleccionada no existe.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Ya existe un usuario con ese correo o se presenta un conflicto de integridad.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno al registrar el usuario.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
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
