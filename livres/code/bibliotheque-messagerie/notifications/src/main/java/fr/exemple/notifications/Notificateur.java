package fr.exemple.notifications;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Lit le sujet bibliotheque.emprunts et prévient les membres.
 * Toutes les instances du groupe « notifications » se partagent les partitions du sujet :
 * chaque message est traité par une seule d'entre elles.
 */
@Component
public class Notificateur {

    private static final Logger LOG = LoggerFactory.getLogger(Notificateur.class);

    private final BoiteEnvoi boite;

    Notificateur(BoiteEnvoi boite) {
        this.boite = boite;
    }

    @KafkaListener(topics = "bibliotheque.emprunts", groupId = "notifications")
    void recevoir(EvenementEmprunt e,
                  @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                  @Header(KafkaHeaders.OFFSET) long position) {
        String texte = switch (e.type()) {
            case "EMPRUNT" -> "vous avez emprunté « " + e.titre() + " », à rendre le " + e.date();
            case "RETOUR" -> "merci d'avoir rendu « " + e.titre() + " »"
                    + (e.joursDeRetard() > 0 ? " (" + e.joursDeRetard() + " jours de retard)" : "");
            case "RETARD" -> "rappel : « " + e.titre() + " » devait revenir le " + e.date()
                    + " (" + e.joursDeRetard() + " jours de retard)";
            default -> throw new IllegalArgumentException("type inconnu : " + e.type());
        };
        String notification = "membre " + e.idMembre() + " : " + texte;
        boite.envoyer(notification);
        LOG.info("[partition {}, position {}] {}", partition, position, notification);
    }
}
