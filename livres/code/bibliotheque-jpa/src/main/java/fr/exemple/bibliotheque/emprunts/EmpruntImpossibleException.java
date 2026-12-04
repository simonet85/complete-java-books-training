package fr.exemple.bibliotheque.emprunts;

public class EmpruntImpossibleException extends RuntimeException {

    public EmpruntImpossibleException(String message) {
        super(message);
    }
}
