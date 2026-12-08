package bibliotheque.service;

/** Non vérifiée : demander un ISBN inexistant est une erreur de l'appelant (chapitre 3). */
public class LivreIntrouvableException extends RuntimeException {
    public LivreIntrouvableException(String isbn) {
        super("Aucun livre avec l'ISBN " + isbn);
    }
}
