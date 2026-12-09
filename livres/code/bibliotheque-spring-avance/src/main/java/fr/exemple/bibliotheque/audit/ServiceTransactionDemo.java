package fr.exemple.bibliotheque.audit;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@Service
public class ServiceTransactionDemo {

    private final JournalAuditService audit;
    private final JournalAuditRepository journal;
    private final Clock horloge;

    public ServiceTransactionDemo(JournalAuditService audit, JournalAuditRepository journal, Clock horloge) {
        this.audit = audit;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Transactional
    public void nouvelleTransactionSurvit() {
        audit.enregistrerDansNouvelleTransaction("DEMO_REQUIRES_NEW", "1",
                "Ligne écrite dans une transaction indépendante");
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "La transaction appelante est annulée, la ligne indépendante reste");
    }

    @Transactional
    public void transactionCouranteDisparait() {
        audit.enregistrerAvecLaTransaction("DEMO_REQUIRED", "1",
                "Ligne écrite dans la transaction appelante");
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "La transaction appelante est annulée, la ligne disparaît avec elle");
    }

    @Transactional
    public void autoInvocationIgnoreLeProxy() {
        ecrireEnNouvelleTransaction();
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "L'appel interne contourne le proxy : la propagation n'est pas appliquée");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ecrireEnNouvelleTransaction() {
        journal.save(new JournalAudit("DEMO_AUTO_INVOCATION", "1",
                "Cette ligne devait survivre mais rejoint la transaction appelante",
                LocalDateTime.now(horloge)));
    }
}
