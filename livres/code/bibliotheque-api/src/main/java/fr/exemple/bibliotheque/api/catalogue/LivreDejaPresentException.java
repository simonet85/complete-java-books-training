package fr.exemple.bibliotheque.api.catalogue;

public class LivreDejaPresentException extends RuntimeException {

    public LivreDejaPresentException(String isbn) {
        super("Un livre porte déjà l'ISBN " + isbn);
    }
}
