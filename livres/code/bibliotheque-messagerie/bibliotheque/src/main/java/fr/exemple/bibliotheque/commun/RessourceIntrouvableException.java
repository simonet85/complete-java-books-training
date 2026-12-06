package fr.exemple.bibliotheque.commun;

/** Levée quand l'élément demandé n'existe pas : traduite en HTTP 404 Not Found. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
