package fr.exemple.bibliotheque.qualite.propre;

import java.util.Objects;

/** Un livre du catalogue, immuable. */
public record Livre(Isbn isbn, String titre, String auteur, int annee, Categorie categorie) {

    public static final int ANNEE_MIN = 1450;
    public static final int ANNEE_MAX = 2100;

    public Livre {
        Objects.requireNonNull(isbn, "isbn");
        Objects.requireNonNull(categorie, "categorie");
        requireTexte(titre, "titre");
        requireTexte(auteur, "auteur");
        if (annee < ANNEE_MIN || annee > ANNEE_MAX) {
            throw new IllegalArgumentException("Annee hors bornes : " + annee);
        }
    }

    private static void requireTexte(String valeur, String nom) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(nom + " absent");
        }
    }

    public String resume() {
        return titre + " (" + annee + ")";
    }
}
