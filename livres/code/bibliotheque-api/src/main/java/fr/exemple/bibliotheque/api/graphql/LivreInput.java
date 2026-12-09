package fr.exemple.bibliotheque.api.graphql;

public record LivreInput(String isbn, String titre, String auteur, int annee, String genre) {
}
