package fr.exemple.bibliotheque.commun;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.time.Clock;

/**
 * Producteur CDI : Clock n'est pas une classe à nous, on dit donc à CDI comment en fabriquer une.
 * Partout où l'on écrit « @Inject Clock horloge », CDI appelle cette méthode.
 */
@ApplicationScoped
public class HorlogeProducteur {

    @Produces
    @ApplicationScoped
    Clock horloge() {
        return Clock.systemDefaultZone();
    }
}
