package fr.exemple.bibliotheque.emprunt;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Écoute les événements EmpruntEffectue : le service ne le connaît même pas.
 * @TransactionalEventListener attend que la transaction de l'emprunt soit validée (commit) :
 * un emprunt annulé n'est ni écrit au journal, ni compté.
 */
@Component
public class JournalEmprunts {

    private static final Logger LOG = LoggerFactory.getLogger(JournalEmprunts.class);

    private final Counter compteur;

    JournalEmprunts(MeterRegistry registre) {
        // une métrique, visible sur /actuator/metrics/bibliotheque.emprunts
        this.compteur = Counter.builder("bibliotheque.emprunts")
                .description("Emprunts effectués depuis le démarrage")
                .register(registre);
    }

    @TransactionalEventListener
    void surEmprunt(EmpruntEffectue evenement) {
        compteur.increment();
        LOG.info("journal : emprunt n° {} validé, {} emprunts depuis le démarrage",
                evenement.idEmprunt(), (long) compteur.count());
    }
}
