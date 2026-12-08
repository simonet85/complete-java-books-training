package fr.exemple.bibliotheque.application.port.sortie;

import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;

import java.util.List;
import java.util.Optional;

public interface DepotLivres {

    void enregistrer(Livre livre);

    Optional<Livre> parIsbn(Isbn isbn);

    /** Lecture verrouillée pour sérialiser les emprunts d'un même livre. */
    Optional<Livre> parIsbnVerrouille(Isbn isbn);

    List<Livre> tous();
}
