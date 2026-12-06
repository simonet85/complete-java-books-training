package bibliotheque.service;

/** Vérifiée : un refus d'emprunt est un cas métier prévisible que l'appelant doit gérer. */
public class EmpruntImpossibleException extends Exception {
    public EmpruntImpossibleException(String message) {
        super(message);
    }
}
