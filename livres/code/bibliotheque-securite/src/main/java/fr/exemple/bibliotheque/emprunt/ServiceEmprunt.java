package fr.exemple.bibliotheque.emprunt;

import fr.exemple.bibliotheque.commun.BibliothequeProprietes;
import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.commun.RessourceIntrouvableException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreRepository;
import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import fr.exemple.bibliotheque.securite.UtilisateurCourant;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les règles de la bibliothèque. Toutes ses dépendances arrivent par le constructeur. */
@Service
@Transactional(readOnly = true)         // par défaut : lecture seule ; les écritures le redisent
public class ServiceEmprunt {

    private final EmpruntRepository emprunts;
    private final LivreRepository livres;
    private final MembreRepository membres;
    private final PolitiqueRetard politique;
    private final BibliothequeProprietes proprietes;
    private final Clock horloge;
    private final ApplicationEventPublisher evenements;
    private final UtilisateurCourant utilisateur;

    ServiceEmprunt(EmpruntRepository emprunts, LivreRepository livres, MembreRepository membres,
                   PolitiqueRetard politique, BibliothequeProprietes proprietes, Clock horloge,
                   ApplicationEventPublisher evenements, UtilisateurCourant utilisateur) {
        this.emprunts = emprunts;
        this.livres = livres;
        this.membres = membres;
        this.politique = politique;
        this.proprietes = proprietes;
        this.horloge = horloge;
        this.evenements = evenements;
        this.utilisateur = utilisateur;
    }

    @Transactional
    public Emprunt emprunter(String isbn, Long idMembre) {
        verifierProprietaire(idMembre);        // un adhérent n'emprunte que pour lui-même
        Livre livre = livres.findByIsbn(isbn)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun livre avec l'ISBN " + isbn));
        Membre membre = membres.findById(idMembre)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun membre n° " + idMembre));
        if (emprunts.existsByLivreIdAndRetourIsNull(livre.getId())) {
            throw new RegleMetierException(livre.getTitre() + " est déjà emprunté");
        }
        int max = proprietes.maxEmprunts();
        if (emprunts.countByMembreIdAndRetourIsNull(idMembre) >= max) {
            throw new RegleMetierException("limite de " + max + " emprunts atteinte");
        }
        Emprunt emprunt = emprunts.save(new Emprunt(livre, membre, aujourdhui(), proprietes.dureeJours()));
        evenements.publishEvent(new EmpruntEffectue(isbn, idMembre));
        return emprunt;
    }

    @Transactional
    public Emprunt rendre(Long idEmprunt) {
        Emprunt emprunt = emprunts.findById(idEmprunt)
                .orElseThrow(() -> new RessourceIntrouvableException("aucun emprunt n° " + idEmprunt));
        verifierProprietaire(emprunt.getMembre().getId());   // le prêt doit être le vôtre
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

    /** Les prêts d'un membre, visibles par ce membre ou par un bibliothécaire. */
    public List<Emprunt> empruntsDuMembre(Long idMembre) {
        verifierProprietaire(idMembre);
        return emprunts.findByMembreId(idMembre);
    }

    public LocalDate dateCourante() {
        return aujourdhui();
    }

    /** La règle d'appartenance vit ici, dans le service : un contrôleur ne suffit pas. */
    private void verifierProprietaire(Long idMembre) {
        if (!utilisateur.estBibliothecaire() && !utilisateur.idMembre().equals(idMembre)) {
            throw new AccessDeniedException("seul le membre concerné ou un bibliothécaire peut agir");
        }
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
