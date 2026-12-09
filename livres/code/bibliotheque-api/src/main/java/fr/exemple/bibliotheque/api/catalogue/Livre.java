package fr.exemple.bibliotheque.api.catalogue;

public record Livre(String isbn, String titre, String auteur, int annee, String genre, boolean disponible) {
}
