package fr.exemple.bibliotheque.patterns.adaptateur;

/** L'erreur propriétaire de l'ancien catalogue. */
public final class CatalogueLegacyException extends RuntimeException {

    public CatalogueLegacyException(String message) {
        super(message);
    }
}
