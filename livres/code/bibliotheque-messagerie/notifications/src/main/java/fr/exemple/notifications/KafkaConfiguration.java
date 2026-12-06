package fr.exemple.notifications;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.util.backoff.FixedBackOff;

@Configuration(proxyBeanMethods = false)
public class KafkaConfiguration {

    public static final String SUJET_ERREURS = "bibliotheque.emprunts.erreurs";

    private static final Logger LOG = LoggerFactory.getLogger(KafkaConfiguration.class);

    /** Le texte JSON du message devient le paramètre EvenementEmprunt de l'écouteur. */
    @Bean
    StringJacksonJsonMessageConverter convertisseur() {
        return new StringJacksonJsonMessageConverter();
    }

    /** Le sujet des messages qu'on n'a pas pu traiter (« lettres mortes »). */
    @Bean
    NewTopic sujetErreurs() {
        return TopicBuilder.name(SUJET_ERREURS).partitions(1).replicas(1).build();
    }

    /**
     * En cas d'erreur : deux nouvelles tentatives, à une seconde d'intervalle ; puis le message
     * est recopié dans le sujet des erreurs, et la lecture continue avec le suivant.
     * Un message illisible (pas du JSON) n'est pas retenté : il ne deviendra jamais lisible.
     */
    @Bean
    DefaultErrorHandler gestionErreurs(KafkaTemplate<Object, Object> kafka) {
        DeadLetterPublishingRecoverer versErreurs = new DeadLetterPublishingRecoverer(kafka,
                (message, erreur) -> {
                    Throwable cause = NestedExceptionUtils.getMostSpecificCause(erreur);
                    LOG.warn("[partition {}, position {}] vers {} : {}", message.partition(), message.offset(),
                            SUJET_ERREURS, cause.getClass().getSimpleName());
                    return new TopicPartition(SUJET_ERREURS, -1);    // -1 : Kafka choisit la partition
                });
        return new DefaultErrorHandler(versErreurs, new FixedBackOff(1000L, 2));
    }
}
