package fr.exemple.bibliotheque;

/** Levée quand une règle de la bibliothèque interdit un emprunt ou un retour. */
public class EmpruntImpossibleException extends RuntimeException {

    public EmpruntImpossibleException(String message) {
        super(message);
    }
}
