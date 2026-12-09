package fr.exemple.bibliotheque.api.graphql;

import fr.exemple.bibliotheque.api.catalogue.Livre;

public record LivreGraphql(String isbn, String titre, String auteur, int annee,
        String genre, boolean disponible) {

    public static LivreGraphql depuis(Livre livre) {
        return new LivreGraphql(livre.isbn(), livre.titre(), livre.auteur(), livre.annee(),
                livre.genre(), livre.disponible());
    }
}
