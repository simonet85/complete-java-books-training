package fr.exemple.assistant.ia;

import java.nio.charset.StandardCharsets;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

/**
 * Le client de Claude pour toute l'application. Spring Boot fournit un ChatClient.Builder déjà
 * relié au modèle (application.properties) ; on y ajoute la consigne du bibliothécaire (prompts/systeme.st).
 */
@Configuration(proxyBeanMethods = false)
public class ClaudeConfiguration {

    @Bean
    ChatClient bibliothecaire(ChatClient.Builder builder,
                              @Value("classpath:prompts/systeme.st") Resource consigne) {
        // UTF_8 : sans lui, Spring AI lirait le fichier dans l'encodage par défaut de Java,
        // qui est Windows-1252 sous Windows avec Java 17 (chapitre 1, encadré Piège)
        return builder.defaultSystem(consigne, StandardCharsets.UTF_8).build();
    }
}
