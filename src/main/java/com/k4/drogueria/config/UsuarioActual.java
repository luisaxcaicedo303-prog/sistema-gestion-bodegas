package com.k4.drogueria.config;

import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

// Dice que usuario esta haciendo la peticion
@Component
public class UsuarioActual {

    private final UsuarioRepository usuarioRepository;

    public UsuarioActual(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Devuelve el id del usuario del token
    public Long id() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        Object principal = autenticacion == null ? null : autenticacion.getPrincipal();

        if (!(principal instanceof String)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Debes iniciar sesión con un token válido");
        }

        String correo = (String) principal;

        return usuarioRepository.findByCorreo(correo)
                .map(Usuario::getId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "El usuario del token ya no existe"));
    }
}