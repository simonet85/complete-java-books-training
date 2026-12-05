package fr.exemple.bibliotheque.emprunt;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import java.util.concurrent.atomic.AtomicLong;

/** Écoute les événements EmpruntEffectue : le service n'a même pas besoin de le connaître. */
@ApplicationScoped
public class JournalEmprunts {

    private final AtomicLong total = new AtomicLong();

    void surEmprunt(@Observes EmpruntEffectue evenement) {
        long n = total.incrementAndGet();
        Log.infof("Emprunt n° %d : livre %s, membre %d", n, evenement.isbn(), evenement.idMembre());
    }

    public long total() {
        return total.get();
    }
}
