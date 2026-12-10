package fr.exemple.bibliotheque.patterns.adaptateur;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import java.util.List;
import java.util.Optional;

/** Ce que le reste du programme attend d'un catalogue. */
public interface SourceLivres {

    Optional<Livre> parIsbn(String isbn);

    List<Livre> tous();
}
