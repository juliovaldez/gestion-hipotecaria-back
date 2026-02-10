package com.defersoft.gestion.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI / Swagger UI para el backend.
 *
 * Endpoints principales:
 * - Documentación JSON: /v3/api-docs
 * - Swagger UI:        /swagger-ui/index.html
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Sistema de Gestión Hipotecaria - API",
                version = "v1",
                description = "API REST para gestión de expedientes hipotecarios (usuarios, brokers, clientes, documentos, paquetes y notificaciones).",
                contact = @Contact(
                        name = "Defersoft",
                        email = "contacto@defersoft.com"
                ),
                license = @License(
                        name = "Propietario - Defersoft",
                        url = "https://defersoft.com"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Desarrollo local"
                )
        }
)
public class OpenApiConfig {

    /**
     * Grupo principal de endpoints de la API v1.
     * Incluye todos los endpoints bajo /api/v1/**
     */
    @Bean
    public GroupedOpenApi apiV1GroupedOpenApi() {
        return GroupedOpenApi.builder()
                .group("api-v1")
                .pathsToMatch("/api/v1/**")
                .build();
    }
}

