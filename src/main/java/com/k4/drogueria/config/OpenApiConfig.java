package com.k4.drogueria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion central de OpenAPI para LogiTrack.
 * El esquema JWT aparece en Swagger mediante Authorize, pero no se aplica
 * globalmente: cada controlador protegido declara su requisito de seguridad.
 * Asi login, registro y catalogos publicos no muestran el candado.
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack - API de gestion de bodegas")
                        .version("1.0.0")
                        .description("API REST para la gestion centralizada de bodegas, productos, inventarios y movimientos. "
                                + "Incluye trazabilidad mediante auditoria, autenticacion JWT, control de acceso por roles "
                                + "y reportes operativos. Para probar operaciones protegidas, inicia sesion en "
                                + "POST /auth/login, copia el token recibido y utiliza el boton Authorize. "
                                + "Pega solamente el token; Swagger agrega el prefijo Bearer automaticamente.")
                        .contact(new Contact()
                                .name("Equipo de desarrollo LogiTrack"))
                        .license(new License()
                                .name("Uso academico - Proyecto LogiTrack")))
                .tags(java.util.List.of(
                        new Tag().name("Autenticacion").description("Inicio de sesion y registro de usuarios."),
                        new Tag().name("Catalogos").description("Datos de referencia para formularios."),
                        new Tag().name("Bodegas").description("Administracion y consulta de sedes de almacenamiento."),
                        new Tag().name("Productos").description("Catalogo de productos y consulta de precios."),
                        new Tag().name("Inventario").description("Existencias por producto y bodega."),
                        new Tag().name("Movimientos").description("Entradas, salidas y transferencias de inventario."),
                        new Tag().name("Solicitudes de transferencia").description("Solicitudes entre bodegas y su aprobacion."),
                        new Tag().name("Solicitudes de acceso").description("Revision de solicitudes de acceso de usuarios."),
                        new Tag().name("Usuarios").description("Consulta y administracion de usuarios y roles."),
                        new Tag().name("Auditoria").description("Trazabilidad de operaciones y cambios registrados."),
                        new Tag().name("Reportes").description("Indicadores y resumenes operativos.")))
                .components(new Components().addSecuritySchemes(
                        ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Autenticacion mediante token JWT. Inicia sesion en /auth/login y pega aqui el token recibido, sin escribir Bearer.")));
    }
}
