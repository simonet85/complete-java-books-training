package fr.exemple.bibliotheque.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI entete() {
        return new OpenAPI().info(new Info()
                .title("API de la bibliothèque")
                .version("2.0.0")
                .description("Trois façons d'exposer le même catalogue : URI versionnée, "
                        + "en-tête, type de média. Les chemins /api/v1 et /api/v2 sont figés ; "
                        + "/api/livres négocie sa version.")
                .contact(new Contact().name("Atelier bibliothèque").url("https://bibliotheque.exemple"))
                .license(new License().name("Usage pédagogique")));
    }

    @Bean
    OpenApiCustomizer serveurRelatif() {
        return openApi -> openApi.setServers(java.util.List.of(new Server().url("/")));
    }

    @Bean
    GroupedOpenApi groupeV1() {
        return GroupedOpenApi.builder().group("v1").pathsToMatch("/api/v1/**").build();
    }

    @Bean
    GroupedOpenApi groupeV2() {
        return GroupedOpenApi.builder().group("v2").pathsToMatch("/api/v2/**").build();
    }

    @Bean
    GroupedOpenApi groupeNegocie() {
        return GroupedOpenApi.builder().group("negocie").pathsToMatch("/api/livres").build();
    }
}
