package fr.exemple.bibliotheque.application.resultat;

import fr.exemple.bibliotheque.domaine.livre.Livre;

public record LivreVue(String isbn, String titre, String auteur, String genre,
                       int exemplaires, int disponibles) {

    public static LivreVue de(Livre livre, int disponibles) {
        return new LivreVue(livre.isbn().valeur(), livre.titre(), livre.auteur(),
                livre.genre(), livre.exemplaires(), disponibles);
    }
}
