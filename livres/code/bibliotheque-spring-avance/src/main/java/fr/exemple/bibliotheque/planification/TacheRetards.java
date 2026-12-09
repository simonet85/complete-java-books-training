package fr.exemple.bibliotheque.planification;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fr.exemple.bibliotheque.emprunt.Emprunt;
import fr.exemple.bibliotheque.emprunt.EmpruntRepository;

@Component
@Profile("!test")
public class TacheRetards {

    public static final String CLE_VERROU = "biblio:verrou:retards";

    private static final Logger journal = LoggerFactory.getLogger(TacheRetards.class);

    private final EmpruntRepository emprunts;
    private final VerrouRedis verrou;
    private final Clock horloge;
    private final Duration dureeVerrou;
    private final AtomicLong executions = new AtomicLong();
    private final AtomicLong refus = new AtomicLong();
    private volatile Instant derniereExecution;
    private volatile int derniersRetards;

    public TacheRetards(EmpruntRepository emprunts, VerrouRedis verrou, Clock horloge,
            @Value("${bibliotheque.tache.verrou}") Duration dureeVerrou) {
        this.emprunts = emprunts;
        this.verrou = verrou;
        this.horloge = horloge;
        this.dureeVerrou = dureeVerrou;
    }

    @Scheduled(fixedDelayString = "${bibliotheque.tache.delai}")
    public void signalerLesRetards() {
        String jeton = verrou.acquerir(CLE_VERROU, dureeVerrou);
        if (jeton == null) {
            refus.incrementAndGet();
            return;
        }
        try {
            List<Emprunt> retards = emprunts.findAllByRetourIsNullAndFinPrevueBeforeOrderByFinPrevueAsc(
                    LocalDate.now(horloge));
            derniersRetards = retards.size();
            executions.incrementAndGet();
            derniereExecution = Instant.now();
            journal.info("[tache] {} emprunt(s) en retard", retards.size());
        } finally {
            verrou.liberer(CLE_VERROU, jeton);
        }
    }

    public TacheVue vue() {
        return new TacheVue(executions.get(), refus.get(), derniersRetards, derniereExecution);
    }

    public record TacheVue(long executions, long refus, int retards, Instant derniereExecution) {
    }
}
