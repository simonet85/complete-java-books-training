package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import fr.exemple.bibliotheque.patterns.pret.ReglePret;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/** Construit un emprunt par étapes et refuse un objet incomplet. */
public final class EmpruntBuilder {

    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    private final Livre livre;
    private final Membre membre;
    private LocalDate date = LocalDate.now();
    private Integer duree;
    private String id;

    private EmpruntBuilder(Livre livre, Membre membre) {
        this.livre = Objects.requireNonNull(livre, "livre");
        this.membre = Objects.requireNonNull(membre, "membre");
    }

    public static EmpruntBuilder pour(Livre livre, Membre membre) {
        return new EmpruntBuilder(livre, membre);
    }

    public static void reinitialiserCompteur() {
        COMPTEUR.set(0);
    }

    public EmpruntBuilder le(LocalDate date) {
        this.date = Objects.requireNonNull(date, "date");
        return this;
    }

    public EmpruntBuilder duree(int jours) {
        this.duree = jours;
        return this;
    }

    public EmpruntBuilder identifiant(String identifiant) {
        this.id = identifiant;
        return this;
    }

    public Emprunt construire() {
        if (!membre.actif()) {
            throw new IllegalStateException("le membre " + membre.id() + " est inactif");
        }
        ReglePret regle = ReglesPret.pour(membre);
        int jours = duree == null ? regle.dureeJours(membre) : duree;
        if (jours <= 0) {
            throw new IllegalArgumentException("la durée doit être positive");
        }
        String numero = id == null ? "E-" + COMPTEUR.incrementAndGet() : id;
        return new Emprunt(numero, livre, membre, date, date.plusDays(jours), regle);
    }
}
