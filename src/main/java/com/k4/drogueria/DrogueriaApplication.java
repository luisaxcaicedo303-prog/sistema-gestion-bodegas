package com.k4.drogueria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

// Clase principal: desde aqui arranca todo el proyecto
@SpringBootApplication
public class DrogueriaApplication {

	public static void main(String[] args) {
		// Enciende Spring Boot
		SpringApplication.run(DrogueriaApplication.class, args);

		// Mensaje para saber que arranco bien
		System.out.println("LogiTrack iniciado correctamente.");
	}

	// Configuracion adicional del proyecto
	@Configuration
	public static class MyConfiguration {
		// CORS: permite que el frontend se conecte con el backend
		@Bean
		public WebMvcConfigurer corsConfigurer() {
			return new WebMvcConfigurer() {
				@Override
				public void addCorsMappings(CorsRegistry registry) {
					// Aplica para todas las rutas
					registry.addMapping("/**")

							// Paginas que pueden conectarse: React local y Vercel
							.allowedOriginPatterns(
									"http://localhost:5173",
									"https://*.vercel.app"
							)

							// Tipos de peticiones permitidas
							.allowedMethods(
									"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
							)

							// Deja enviar el token
							.allowedHeaders("*")

							// Deja que el frontend lea el token de la respuesta
							.exposedHeaders("Authorization")

							// No usa cookies
							.allowCredentials(false);
				}
			};
		}
	}
}
