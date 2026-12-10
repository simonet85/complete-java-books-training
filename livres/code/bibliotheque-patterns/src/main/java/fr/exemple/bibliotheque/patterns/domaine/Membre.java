package fr.exemple.bibliotheque.patterns.domaine;

import java.util.Objects;

/** Un adhérent de la bibliothèque. */
public record Membre(String id, String nom, CategorieAdherent categorie, boolean actif) {

    public Membre {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(categorie, "categorie");
        if (id.isBlank() || nom.isBlank()) {
            throw new IllegalArgumentException("id et nom sont obligatoires");
        }
    }

    public boolean estActif() {
        return actif;
    }

    public String description() {
        return nom + " (" + categorie.libelle() + ")";
    }
}
