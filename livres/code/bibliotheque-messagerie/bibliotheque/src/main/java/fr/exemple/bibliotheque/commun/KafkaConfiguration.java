package fr.exemple.bibliotheque.commun;

import fr.exemple.bibliotheque.emprunt.PublicationKafka;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Le sujet de la bibliothèque, créé au démarrage s'il n'existe pas (par KafkaAdmin, fourni par Spring Boot). */
@Configuration(proxyBeanMethods = false)
public class KafkaConfiguration {

    @Bean
    NewTopic sujetEmprunts() {
        return TopicBuilder.name(PublicationKafka.SUJET)
                .partitions(3)          // jusqu'à trois lecteurs en parallèle dans un même groupe
                .replicas(1)            // un seul courtier dans l'atelier ; 3 en production
                .build();
    }
}
