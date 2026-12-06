package fr.exemple.bibliotheque.commun;

/** Levée quand une règle de la bibliothèque est violée : traduite en HTTP 409 Conflict. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
