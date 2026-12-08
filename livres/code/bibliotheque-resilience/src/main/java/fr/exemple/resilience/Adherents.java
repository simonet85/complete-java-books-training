package fr.exemple.resilience;

/** L'accès aux adhérents, réel en HTTP, simulé dans les tests de la saga. */
public interface Adherents {

    record Adherent(String id, String nom, boolean actif) {}

    Adherent chercher(String id) throws Exception;

    final class IntrouvableException extends Exception {
        public IntrouvableException(String id) {
            super("adherent inconnu : " + id);
        }
    }

    final class IndisponibleException extends Exception {
        public IndisponibleException(String message) {
            super(message);
        }
    }
}
