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

// Revisa el token en cada peticion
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

        // El token llega en el encabezado Authorization
        String encabezado = request.getHeader("Authorization");

        // Si no hay token, sigue sin usuario
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Quita la palabra "Bearer " y deja solo el token
        String token = encabezado.substring(7);

        // Si el token esta mal o vencido, sigue sin usuario
        if (!jwtService.esTokenValido(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Saca el correo que esta dentro del token
        String correo = jwtService.extraerCorreo(token);

        // Solo si todavia no hay un usuario en la peticion
        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            // Busca al usuario por su correo
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                    .orElse(null);

            // Debe existir y estar activo
            if (usuario != null && usuario.getEstado() == EstadoUsuario.ACTIVO) {

                // Trae sus roles
                List<UsuarioBodegaRol> asignaciones =
                        usuarioBodegaRolRepository.findByUsuarioId(usuario.getId());

                // Pasa los roles al formato que entiende Spring Security
                List<SimpleGrantedAuthority> autoridades = new ArrayList<>();

                for (UsuarioBodegaRol asignacion : asignaciones) {
                    String rol = asignacion.getRol().getNombre();
                    autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));

                    // admin sin bodega = administrador global
                    if ("ADMIN".equals(rol) && asignacion.getBodega() == null) {
                        autoridades.add(new SimpleGrantedAuthority("ADMIN_GLOBAL"));
                    }
                }

                // Crea el usuario de esta peticion con sus roles
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario.getCorreo(),
                                null,
                                autoridades
                        );

                // Guarda el id para que la auditoria sepa quien hizo el cambio
                autenticacion.setDetails(usuario.getId());

                // Deja al usuario como logueado en esta peticion
                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);
            }
        }

        // Sigue con la peticion
        filterChain.doFilter(request, response);
    }
}