package com.k4.drogueria.config;

import com.k4.drogueria.exception.JsonAccessDeniedHandler;
import com.k4.drogueria.exception.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Configuracion general de seguridad de la aplicacion
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final JsonAuthenticationEntryPoint entryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtFilter jwtFilter,
            JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler
    ) {
        this.jwtFilter = jwtFilter;
        this.entryPoint = entryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    // Define que rutas son publicas y cuales necesitan autenticacion
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Permite las peticiones del frontend (CORS)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Desactiva CSRF porque trabajamos con JWT
                .csrf(csrf -> csrf.disable())

                // Sin sesiones: cada peticion trae su token
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Errores de seguridad en JSON: 401 sin token y 403 sin permiso
                .exceptionHandling(error -> error
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // Define los permisos de acceso a los endpoints
                .authorizeHttpRequests(auth -> auth

                        // Permite las peticiones OPTIONS del navegador
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Rutas publicas: login y registro
                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/login",
                                "/auth/register"
                        ).permitAll()

                        // Listas del formulario de registro: ciudades y bodegas
                        .requestMatchers(
                                HttpMethod.GET,
                                "/catalogos/ciudades",
                                "/catalogos/bodegas"
                        ).permitAll()

                        // Documentacion de la API
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Todo lo demas requiere un token valido
                        .anyRequest().authenticated()
                )

                // El JwtFilter lee el token antes que el filtro de login de Spring
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Configura la comunicacion entre el frontend y Spring Boot
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuracion = new CorsConfiguration();

        // React (5173) y Live Server (5500) para el frontend HTML
        configuracion.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        "http://localhost:5500",
                        "http://127.0.0.1:5500"
                )
        );

        configuracion.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuracion.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuracion.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource origen =
                new UrlBasedCorsConfigurationSource();

        origen.registerCorsConfiguration("/**", configuracion);

        return origen;
    }
}