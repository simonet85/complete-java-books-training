package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreRepository;
import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les règles de la bibliothèque, instrumentées : une observation, un compteur, un journal. */
@Service
@Transactional(readOnly = true)         // par défaut : lecture seule ; les écritures le redisent
public class ServiceEmprunt {

    private static final Logger log = LoggerFactory.getLogger(ServiceEmprunt.class);

    private final EmpruntRepository emprunts;
    private final LivreRepository livres;
    private final MembreRepository membres;
    private final PolitiqueRetard politique;
    private final BibliothequeProprietes proprietes;
    private final Clock horloge;
    private final MeterRegistry metres;
    private final ObservationRegistry observations;

    ServiceEmprunt(EmpruntRepository emprunts, LivreRepository livres, MembreRepository membres,
                   PolitiqueRetard politique, BibliothequeProprietes proprietes, Clock horloge,
                   MeterRegistry metres, ObservationRegistry observations) {
        this.emprunts = emprunts;
        this.livres = livres;
        this.membres = membres;
        this.politique = politique;
        this.proprietes = proprietes;
        this.horloge = horloge;
        this.metres = metres;
        this.observations = observations;
    }

    @Transactional
    public Emprunt emprunter(String isbn, Long idMembre) {
        // Une observation « bibliotheque.emprunt » : Micrometer en fait une trace
        // quand le pont OpenTelemetry est là, et ne coûte presque rien sinon.
        return Observation.createNotStarted("bibliotheque.emprunt", observations)
                .lowCardinalityKeyValue("operation", "emprunt")
                .observe(() -> emprunterInterne(isbn, idMembre));
    }

    private Emprunt emprunterInterne(String isbn, Long idMembre) {
        Livre livre = livres.findByIsbn(isbn)
                .orElseThrow(() -> refuse("aucun livre avec l'ISBN " + isbn));
        Membre membre = membres.findById(idMembre)
                .orElseThrow(() -> refuse("aucun membre n° " + idMembre));
        if (emprunts.existsByLivreIdAndRetourIsNull(livre.getId())) {
            throw refuse(livre.getTitre() + " est déjà emprunté");
        }
        int max = proprietes.maxEmprunts();
        if (emprunts.countByMembreIdAndRetourIsNull(idMembre) >= max) {
            throw refuse("limite de " + max + " emprunts atteinte");
        }
        patienterSiDemande();
        Emprunt emprunt = emprunts.save(new Emprunt(livre, membre, aujourdhui(), proprietes.dureeJours()));
        metre("accepte");
        log.info("emprunt accepté : {} par le membre n° {}", isbn, idMembre);
        return emprunt;
    }

    @Transactional
    public Emprunt rendre(Long idEmprunt) {
        Emprunt emprunt = emprunts.findById(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
        if (!emprunt.enCours()) {
            throw new RegleMetierException("l'emprunt n° " + idEmprunt + " est déjà rendu");
        }
        emprunt.rendre(aujourdhui());     // pas de save : l'entité est suivie par JPA
        return emprunt;
    }

    public BigDecimal penalites(Long idMembre) {
        LocalDate jour = aujourdhui();
        return emprunts.findByMembreId(idMembre).stream()
                .map(e -> politique.penalite(e.joursDeRetard(jour)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Emprunt> enRetard() {
        return emprunts.enRetard(aujourdhui());
    }

    /** Un refus est une décision métier, pas une panne : on la compte avant de la lever. */
    private RegleMetierException refuse(String message) {
        metre("refuse");
        return new RegleMetierException(message);
    }

    private void metre(String resultat) {
        metres.counter("bibliotheque.emprunts", "resultat", resultat).increment();
    }

    private void patienterSiDemande() {
        long delai = proprietes.delaiEmpruntMs();
        if (delai <= 0) {
            return;
        }
        try {
            Thread.sleep(delai);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
