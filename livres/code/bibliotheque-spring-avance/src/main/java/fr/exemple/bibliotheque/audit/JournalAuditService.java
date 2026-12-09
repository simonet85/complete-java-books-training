package fr.exemple.bibliotheque.audit;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalAuditService {

    private final JournalAuditRepository journal;
    private final Clock horloge;

    public JournalAuditService(JournalAuditRepository journal, Clock horloge) {
        this.journal = journal;
        this.horloge = horloge;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrerDansNouvelleTransaction(String type, String reference, String message) {
        ecrire(type, reference, message);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void enregistrerAvecLaTransaction(String type, String reference, String message) {
        ecrire(type, reference, message);
    }

    private void ecrire(String type, String reference, String message) {
        journal.save(new JournalAudit(type, reference, message, LocalDateTime.now(horloge)));
    }
}
