package fr.exemple.bibliotheque.patterns.domaine;

import java.util.Objects;

/** Un livre du catalogue. L'ISBN identifie l'ouvrage. */
public record Livre(String isbn, String titre, String auteur) {

    public Livre {
        Objects.requireNonNull(isbn, "isbn");
        Objects.requireNonNull(titre, "titre");
        Objects.requireNonNull(auteur, "auteur");
        if (!isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN attendu sur 13 chiffres : " + isbn);
        }
        if (titre.isBlank() || auteur.isBlank()) {
            throw new IllegalArgumentException("titre et auteur sont obligatoires");
        }
    }

    public String resume() {
        return titre + " — " + auteur;
    }
}
