package com.api.tresvetas.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura los metadatos y los esquemas de seguridad de la documentación OpenAPI.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Define la información general de la API y la autenticación JWT mediante cookie.
     *
     * @return configuración OpenAPI de 3VETAS
     */
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST de 3VETAS")
                        .description("""
                                API REST para la gestión del catálogo, proyectos, optimizaciones y pedidos de 3VETAS.

                                Las respuestas con cuerpo utilizan el formato común `metadata`, `message` y `data`.
                                Las operaciones protegidas requieren la cookie JWT indicada en el esquema de seguridad.
                                Las solicitudes que modifican datos requieren además el token CSRF en la cabecera `X-XSRF-TOKEN`.
                                """)
                        .version("0.0.1-SNAPSHOT"))
                .servers(java.util.List.of(new Server()
                        .url("/api")
                        .description("API con contexto /api")))
                .components(new Components()
                        .addSecuritySchemes("JwtCookie", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("3vetas_access_token")
                                .description("Cookie de autenticación JWT emitida al completar el inicio de sesión.")));
    }
}