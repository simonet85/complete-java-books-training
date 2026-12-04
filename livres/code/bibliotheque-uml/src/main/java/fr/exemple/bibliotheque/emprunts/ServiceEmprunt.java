package fr.exemple.bibliotheque.emprunts;

import fr.exemple.bibliotheque.catalogue.Exemplaire;
import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Les règles d'emprunt : celles du diagramme de séquence du chapitre 4. */
public class ServiceEmprunt {

    static final int DUREE_JOURS = 21;
    static final int MAX_EMPRUNTS = 3;

    private final List<Emprunt> emprunts = new ArrayList<>();
    private final PolitiqueRetard politique;
    private final Clock horloge;

    public ServiceEmprunt(PolitiqueRetard politique, Clock horloge) {
        this.politique = politique;
        this.horloge = horloge;
    }

    public Emprunt emprunter(Membre membre, Livre livre) {
        if (enCours(membre).size() >= MAX_EMPRUNTS) {
            throw new EmpruntImpossibleException("limite de " + MAX_EMPRUNTS + " emprunts atteinte");
        }
        Exemplaire libre = livre.exemplaires().stream()
                .filter(this::estDisponible)
                .findFirst()
                .orElseThrow(() -> new EmpruntImpossibleException(
                        "aucun exemplaire disponible de " + livre.titre()));
        Emprunt emprunt = new Emprunt(libre, membre, aujourdhui(), DUREE_JOURS);
        emprunts.add(emprunt);
        return emprunt;
    }

    public boolean estDisponible(Exemplaire exemplaire) {
        return emprunts.stream()
                .noneMatch(e -> e.exemplaire() == exemplaire && e.etat(aujourdhui()) != EtatEmprunt.RENDU);
    }

    public List<Emprunt> enCours(Membre membre) {
        return emprunts.stream()
                .filter(e -> e.membre() == membre && e.etat(aujourdhui()) != EtatEmprunt.RENDU)
                .toList();
    }

    public double penalites(Membre membre) {
        return emprunts.stream()
                .filter(e -> e.membre() == membre)
                .mapToDouble(e -> politique.penalite(e.joursDeRetard(aujourdhui())))
                .sum();
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
