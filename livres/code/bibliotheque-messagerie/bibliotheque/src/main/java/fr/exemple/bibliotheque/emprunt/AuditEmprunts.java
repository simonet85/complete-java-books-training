package fr.exemple.bibliotheque.emprunt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Écouteur SYNCHRONE : appelé pendant publishEvent, sur le même fil, dans la même transaction.
 * Le service attend qu'il ait fini ; s'il lève une exception, l'emprunt est annulé.
 */
@Component
public class AuditEmprunts {

    private static final Logger LOG = LoggerFactory.getLogger(AuditEmprunts.class);

    @EventListener
    void surEmprunt(EmpruntEffectue evenement) {
        LOG.info("audit : emprunt n° {}, transaction en cours : {}",
                evenement.idEmprunt(), TransactionSynchronizationManager.isActualTransactionActive());
    }
}
