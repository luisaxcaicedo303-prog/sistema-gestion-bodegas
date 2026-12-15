package com.k4.drogueria.service;

import com.k4.drogueria.config.JwtService;
import com.k4.drogueria.dto.request.LoginRequest;
import com.k4.drogueria.dto.response.AsignacionRolResponse;
import com.k4.drogueria.dto.response.AuthResponse;
import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

// Revisa el correo y la contraseña, y entrega el token
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Valida las credenciales e inicia la sesion del usuario
    public AuthResponse iniciarSesion(LoginRequest request) {

        String correo = request.correo()
                .strip()
                .toLowerCase(Locale.ROOT);

        // Busca el usuario por su correo
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contrasena incorrectos"
                ));

        // Revisa la contraseña cifrada
        if (!passwordEncoder.matches(
                request.contrasena(),
                usuario.getContrasena()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contrasena incorrectos"
            );
        }

        // Solo los usuarios activos pueden iniciar sesion
        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no se encuentra activo"
            );
        }

        // Consulta los roles y las bodegas asignadas al usuario
        List<AsignacionRolResponse> asignaciones =
                usuarioBodegaRolRepository.findByUsuarioId(usuario.getId())
                        .stream()
                        .map(this::convertirAsignacion)
                        .toList();

        // Genera el token JWT
        String token = jwtService.generarToken(usuario.getCorreo());

        // Arma la respuesta del login
        return new AuthResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                asignaciones
        );
    }

    // Pasa un rol del usuario a la respuesta
    private AsignacionRolResponse convertirAsignacion(
            UsuarioBodegaRol asignacion
    ) {
        return new AsignacionRolResponse(
                asignacion.getRol().getNombre(),
                asignacion.getBodega() != null
                        ? asignacion.getBodega().getId()
                        : null,
                asignacion.getBodega() != null
                        ? asignacion.getBodega().getNombre()
                        : null
        );
    }
}
