package fr.exemple.bibliotheque.api.catalogue;

public class LivreIntrouvableException extends RuntimeException {

    public LivreIntrouvableException(String isbn) {
        super("Aucun livre pour l'ISBN " + isbn);
    }
}
