package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Les règles de la bibliothèque. Toutes ses dépendances arrivent par le constructeur (CDI). */
@ApplicationScoped
public class ServiceEmprunt {

    public static final int DUREE_JOURS = 21;
    public static final int MAX_EMPRUNTS = 3;

    private final EmpruntRepository emprunts;
    private final MembreRepository membres;
    private final PolitiqueRetard politique;
    private final Clock horloge;
    private final Event<EmpruntEffectue> evenements;

    ServiceEmprunt(EmpruntRepository emprunts, MembreRepository membres,
                   PolitiqueRetard politique, Clock horloge, Event<EmpruntEffectue> evenements) {
        this.emprunts = emprunts;
        this.membres = membres;
        this.politique = politique;
        this.horloge = horloge;
        this.evenements = evenements;
    }

    @fr.exemple.bibliotheque.exercices.Chronometre
    @Transactional
    public Emprunt emprunter(String isbn, Long idMembre) {
        Livre livre = Livre.parIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
        Membre membre = membres.findByIdOptional(idMembre)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + idMembre));
        if (emprunts.livreEmprunte(livre.id)) {
            throw new RegleMetierException(livre.titre + " est déjà emprunté");
        }
        if (emprunts.enCoursPourMembre(idMembre) >= MAX_EMPRUNTS) {
            throw new RegleMetierException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }
        Emprunt emprunt = new Emprunt(livre, membre, aujourdhui(), DUREE_JOURS);
        emprunts.persist(emprunt);
        evenements.fire(new EmpruntEffectue(isbn, idMembre));
        return emprunt;
    }

    @Transactional
    public Emprunt rendre(Long idEmprunt) {
        Emprunt emprunt = emprunts.findByIdOptional(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
        if (!emprunt.enCours()) {
            throw new RegleMetierException("l'emprunt n° " + idEmprunt + " est déjà rendu");
        }
        emprunt.rendre(aujourdhui());     // pas de persist : l'entité est suivie par Hibernate
        return emprunt;
    }

    @Transactional
    public Emprunt prolonger(Long idEmprunt) {
        Emprunt emprunt = emprunts.findByIdOptional(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
        if (!emprunt.enCours()) {
            throw new RegleMetierException("l'emprunt n° " + idEmprunt + " est déjà rendu");
        }
        if (emprunt.joursDeRetard(aujourdhui()) > 0) {
            throw new RegleMetierException("impossible de prolonger un emprunt en retard");
        }
        if (emprunt.dejaProlonge(DUREE_JOURS)) {
            throw new RegleMetierException("l'emprunt n° " + idEmprunt + " a déjà été prolongé");
        }
        emprunt.prolonger(7);
        return emprunt;
    }

    public double penalites(Long idMembre) {
        LocalDate jour = aujourdhui();
        return emprunts.duMembre(idMembre).stream()
                .mapToDouble(e -> politique.penalite(e.joursDeRetard(jour)))
                .sum();
    }

    public List<Emprunt> enRetard() {
        return emprunts.enRetard(aujourdhui());
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
