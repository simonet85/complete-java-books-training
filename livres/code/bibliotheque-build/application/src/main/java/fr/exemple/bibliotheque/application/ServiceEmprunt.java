package fr.exemple.bibliotheque.application;

import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ServiceEmprunt {

    private final Catalogue catalogue;
    private final ReglesPret regles;
    private final List<Emprunt> emprunts = new ArrayList<>();

    public ServiceEmprunt(Catalogue catalogue, ReglesPret regles) {
        this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
        this.regles = Objects.requireNonNull(regles, "regles");
    }

    public Emprunt emprunter(Isbn isbn, int joursConserves) {
        if (joursConserves < 0) {
            throw new IllegalArgumentException("jours negatifs : " + joursConserves);
        }
        Livre livre = catalogue.trouver(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Livre inconnu : " + isbn));
        int retard = Math.max(0, joursConserves - livre.dureePretJours());
        Emprunt emprunt = new Emprunt(livre, joursConserves, retard, regles.penalite(retard));
        emprunts.add(emprunt);
        return emprunt;
    }

    public List<Emprunt> emprunts() {
        return List.copyOf(emprunts);
    }
}
