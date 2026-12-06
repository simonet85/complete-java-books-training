package fr.exemple.bibliotheque.emprunt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Le pont entre les événements de l'application et Kafka : après la validation (commit),
 * chaque événement devient un message du sujet bibliotheque.emprunts.
 * La clé est le numéro du membre : tous les messages d'un membre vont dans la même
 * partition, et sont donc lus dans l'ordre où ils ont été écrits.
 */
@Component
public class PublicationKafka {

    public static final String SUJET = "bibliotheque.emprunts";

    private static final Logger LOG = LoggerFactory.getLogger(PublicationKafka.class);

    private final KafkaTemplate<String, MessageEmprunt> kafka;

    PublicationKafka(KafkaTemplate<String, MessageEmprunt> kafka) {
        this.kafka = kafka;
    }

    @TransactionalEventListener
    void surEmprunt(EmpruntEffectue e) {
        envoyer(MessageEmprunt.de(e));
    }

    @TransactionalEventListener
    void surRetour(RetourEffectue e) {
        envoyer(MessageEmprunt.de(e));
    }

    @TransactionalEventListener
    void surRetard(RetardConstate e) {
        envoyer(MessageEmprunt.de(e));
    }

    private void envoyer(MessageEmprunt message) {
        // send ne bloque pas : le résultat arrive plus tard, sur un fil du producteur Kafka
        kafka.send(SUJET, String.valueOf(message.idMembre()), message)
                .whenComplete((resultat, erreur) -> {
                    if (erreur != null) {
                        LOG.error("message {} n° {} non envoyé", message.type(), message.idEmprunt(), erreur);
                    } else {
                        LOG.info("message {} n° {} envoyé : partition {}, position {}", message.type(),
                                message.idEmprunt(), resultat.getRecordMetadata().partition(),
                                resultat.getRecordMetadata().offset());
                    }
                });
    }
}
