package fr.exemple.bibliotheque.qualite.propre;

import java.time.LocalDate;
import java.util.Objects;

/** Durees, tarifs et fabrication d'un emprunt : les regles metier, sans I/O. */
public class ReglesPret {

    public static final int DUREE_ROMAN_JOURS = 21;
    public static final int DUREE_ESSAI_JOURS = 14;
    public static final int DUREE_BD_JOURS = 7;
    public static final double TARIF_RETARD_PAR_JOUR = 0.15;
    public static final double PLAFOND_AMENDE = 15.0;

    public Emprunt preparer(Isbn isbn, String membre, Categorie categorie,
            LocalDate debut) {
        Objects.requireNonNull(isbn, "isbn");
        Objects.requireNonNull(categorie, "categorie");
        Objects.requireNonNull(debut, "debut");
        return new Emprunt(isbn, membre, debut,
                debut.plusDays(categorie.dureePretJours()), categorie);
    }

    public double amende(int joursRetard) {
        if (joursRetard <= 0) {
            return 0;
        }
        return Math.min(joursRetard * TARIF_RETARD_PAR_JOUR, PLAFOND_AMENDE);
    }
}
