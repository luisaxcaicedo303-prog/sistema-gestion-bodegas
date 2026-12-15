package com.k4.drogueria.config;

import com.k4.drogueria.model.Usuario;
import com.k4.drogueria.model.UsuarioBodegaRol;
import com.k4.drogueria.model.enums.EstadoUsuario;
import com.k4.drogueria.repository.UsuarioBodegaRolRepository;
import com.k4.drogueria.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Filtro encargado de validar los tokens JWT
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRolRepository usuarioBodegaRolRepository;

    public JwtFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository,
            UsuarioBodegaRolRepository usuarioBodegaRolRepository
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.usuarioBodegaRolRepository = usuarioBodegaRolRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Obtiene el encabezado Authorization
        String encabezado = request.getHeader("Authorization");

        // Si no hay token, continua con la siguiente parte de la peticion
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrae el token eliminando la palabra Bearer
        String token = encabezado.substring(7);

        // Comprueba que el token sea valido
        if (!jwtService.esTokenValido(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrae el correo almacenado en el token
        String correo = jwtService.extraerCorreo(token);

        // Evita autenticar nuevamente si ya existe una autenticacion
        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            // Busca al usuario asociado al token
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                    .orElse(null);

            // Comprueba que el usuario exista y siga activo
            if (usuario != null && usuario.getEstado() == EstadoUsuario.ACTIVO) {

                // Consulta los roles asignados al usuario
                List<UsuarioBodegaRol> asignaciones =
                        usuarioBodegaRolRepository.findByUsuarioId(usuario.getId());

                // Convierte los roles en autoridades de Spring Security
                List<SimpleGrantedAuthority> autoridades = new ArrayList<>();

                for (UsuarioBodegaRol asignacion : asignaciones) {
                    String rol = asignacion.getRol().getNombre();
                    autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));

                    // el admin sin bodega es el administrador global
                    if ("ADMIN".equals(rol) && asignacion.getBodega() == null) {
                        autoridades.add(new SimpleGrantedAuthority("ADMIN_GLOBAL"));
                    }
                }

                // Crea la autenticacion del usuario
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario.getCorreo(),
                                null,
                                autoridades
                        );

                // El id viaja en los detalles de la autenticacion: el listener de auditoria
                // lo lee para saber quien hizo cada cambio
                autenticacion.setDetails(usuario.getId());

                // Guarda la autenticacion en el contexto de seguridad
                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);
            }
        }

        // Continua con la peticion
        filterChain.doFilter(request, response);
    }
}