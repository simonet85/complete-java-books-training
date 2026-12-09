package fr.exemple.bibliotheque.emprunt;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.exemple.bibliotheque.audit.JournalAuditService;
import fr.exemple.bibliotheque.commun.RegleMetierException;
import fr.exemple.bibliotheque.livre.Livre;
import fr.exemple.bibliotheque.livre.LivreRepository;
import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;

@Service
public class ServiceEmprunt {

    private final LivreRepository livres;
    private final MembreRepository membres;
    private final EmpruntRepository emprunts;
    private final JournalAuditService audit;
    private final ApplicationEventPublisher evenements;
    private final Clock horloge;
    private final int dureeJours;
    private final BigDecimal penaliteParJour;

    public ServiceEmprunt(LivreRepository livres, MembreRepository membres, EmpruntRepository emprunts,
            JournalAuditService audit, ApplicationEventPublisher evenements, Clock horloge,
            @Value("${bibliotheque.duree-jours}") int dureeJours,
            @Value("${bibliotheque.penalite-par-jour}") BigDecimal penaliteParJour) {
        this.livres = livres;
        this.membres = membres;
        this.emprunts = emprunts;
        this.audit = audit;
        this.evenements = evenements;
        this.horloge = horloge;
        this.dureeJours = dureeJours;
        this.penaliteParJour = penaliteParJour;
    }

    @Transactional
    public EmpruntVue emprunter(String isbn, String membreId) {
        Livre livre = livres.findById(isbn)
                .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                        "Aucun livre avec l'ISBN " + isbn));
        Membre membre = membres.findById(membreId)
                .orElseThrow(() -> new RegleMetierException("ADHERENT_INTROUVABLE",
                        "Aucun adhérent avec l'identifiant " + membreId));
        membre.verifierActif();

        long enCours = emprunts.countByMembreIdAndRetourIsNull(membreId);
        if (enCours >= membre.getFormule().quota()) {
            throw new RegleMetierException("QUOTA_ATTEINT",
                    "L'adhérent " + membreId + " a déjà " + enCours + " emprunts en cours");
        }

        livre.emprunterUn();
        Emprunt emprunt = emprunts.save(Emprunt.ouvrir(isbn, membreId, LocalDate.now(horloge), dureeJours));
        audit.enregistrerAvecLaTransaction("EMPRUNT", emprunt.getId().toString(),
                "Emprunt de " + isbn + " par " + membreId);
        evenements.publishEvent(new EmpruntEffectue(isbn, emprunt.getId(),
                EmpruntEffectue.TypeEmprunt.OUVERT));
        return vue(emprunt);
    }

    @Transactional
    public EmpruntVue rendre(long empruntId) {
        Emprunt emprunt = emprunts.findById(empruntId)
                .orElseThrow(() -> new RegleMetierException("EMPRUNT_INTROUVABLE",
                        "Aucun emprunt avec l'identifiant " + empruntId));
        emprunt.rendre(LocalDate.now(horloge));
        Livre livre = livres.findById(emprunt.getIsbn())
                .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                        "Aucun livre avec l'ISBN " + emprunt.getIsbn()));
        livre.rendreUn();
        audit.enregistrerAvecLaTransaction("RETOUR", emprunt.getId().toString(),
                "Retour de " + emprunt.getIsbn() + " par " + emprunt.getMembreId());
        evenements.publishEvent(new EmpruntEffectue(emprunt.getIsbn(), emprunt.getId(),
                EmpruntEffectue.TypeEmprunt.RENDU));
        return vue(emprunt);
    }

    @Transactional(readOnly = true)
    public List<EmpruntVue> tous() {
        LocalDate reference = LocalDate.now(horloge);
        return emprunts.findAllByOrderByIdAsc().stream().map(e -> vue(e, reference)).toList();
    }

    @Transactional(readOnly = true)
    public EmpruntVue parId(long empruntId) {
        Emprunt emprunt = emprunts.findById(empruntId)
                .orElseThrow(() -> new RegleMetierException("EMPRUNT_INTROUVABLE",
                        "Aucun emprunt avec l'identifiant " + empruntId));
        return vue(emprunt);
    }

    private EmpruntVue vue(Emprunt emprunt) {
        return vue(emprunt, LocalDate.now(horloge));
    }

    private EmpruntVue vue(Emprunt emprunt, LocalDate reference) {
        long retard = emprunt.joursRetard(reference);
        return EmpruntVue.de(emprunt, reference, penaliteParJour.multiply(BigDecimal.valueOf(retard)));
    }
}
