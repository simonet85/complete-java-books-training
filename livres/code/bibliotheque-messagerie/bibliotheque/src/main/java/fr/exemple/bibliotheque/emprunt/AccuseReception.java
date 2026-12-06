package fr.exemple.bibliotheque.emprunt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Écouteur ASYNCHRONE : @Async le fait tourner sur un autre fil (« task-1 »...).
 * Le service n'attend pas ; mais rien ne garantit que l'emprunt soit déjà validé en base.
 */
@Component
public class AccuseReception {

    private static final Logger LOG = LoggerFactory.getLogger(AccuseReception.class);

    @Async
    @EventListener
    void surEmprunt(EmpruntEffectue evenement) {
        LOG.info("accusé de réception pour le membre {} : {}, à rendre le {} (transaction : {})",
                evenement.idMembre(), evenement.titre(), evenement.finPrevue(),
                TransactionSynchronizationManager.isActualTransactionActive());
    }
}
