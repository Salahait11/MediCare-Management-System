package com.hms.projectSpringBoot.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hmsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Clinique Atlas Santé API")
                        .description("API HMS Spring Boot 3.3 pour la clinique Atlas Santé")
                        .version("v1.0.0"))
                .servers(List.of(
                        new Server().url("/api").description("API locale derrière Nginx"),
                        new Server().url("http://localhost:8080").description("Développement local")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentation projet")
                        .url("/docs"));
    }
}