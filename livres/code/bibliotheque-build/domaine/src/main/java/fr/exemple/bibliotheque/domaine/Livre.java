package fr.exemple.bibliotheque.domaine;

import java.util.Objects;

public record Livre(Isbn isbn, String titre, Categorie categorie) {

    public Livre {
        Objects.requireNonNull(isbn, "isbn");
        Objects.requireNonNull(categorie, "categorie");
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("titre obligatoire");
        }
        titre = titre.strip();
    }

    public int dureePretJours() {
        return categorie.dureePretJours();
    }
}
