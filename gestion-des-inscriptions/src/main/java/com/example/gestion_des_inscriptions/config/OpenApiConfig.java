package com.example.gestion_des_inscriptions.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * QUESTION 1.15 : documentation de l'API REST avec Swagger (springdoc-openapi).
 *  - La dépendance springdoc-openapi-starter-webmvc-ui suffit : la doc est générée AUTOMATIQUEMENT
 *    à partir des @RestController (URL, paramètres, corps JSON, codes de réponse).
 *  - Ce bean ajoute seulement un titre, une description et une version.
 *  - Page Swagger UI : http://localhost:8080/swagger-ui.html   (on peut y TESTER chaque endpoint : "Try it out")
 *  - Définition JSON  : http://localhost:8080/v3/api-docs
 *  - Les annotations @Tag / @Operation / @Parameter dans les contrôleurs REST enrichissent la doc.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentationApi() {
        return new OpenAPI().info(new Info()
                .title("API Gestion des inscriptions")
                .description("API REST des inscriptions aux événements (examen MIAGE 28/04/2025)")
                .version("v1"));
    }
}
