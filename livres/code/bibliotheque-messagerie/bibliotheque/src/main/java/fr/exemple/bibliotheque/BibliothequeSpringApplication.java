package fr.exemple.bibliotheque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Le point d'entrée. @SpringBootApplication réunit trois choses :
 *  - @Configuration       : cette classe peut déclarer des beans ;
 *  - @EnableAutoConfiguration : Spring Boot configure ce qu'il trouve (Tomcat, JPA, Oracle...) ;
 *  - @ComponentScan       : les classes annotées de ce paquet et des sous-paquets deviennent des beans.
 * @ConfigurationPropertiesScan cherche en plus les records @ConfigurationProperties.
 */
@SpringBootApplication
@EnableAsync          // les méthodes @Async tournent sur d'autres fils d'exécution (chapitre 1)
@EnableScheduling     // les méthodes @Scheduled sont lancées à heure fixe (chapitre 7)
@ConfigurationPropertiesScan
public class BibliothequeSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliothequeSpringApplication.class, args);
    }
}
