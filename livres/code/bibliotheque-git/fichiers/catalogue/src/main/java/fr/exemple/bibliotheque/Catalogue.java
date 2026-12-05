package fr.exemple.bibliotheque;

import java.util.ArrayList;
import java.util.List;

/** Les livres de la bibliothèque. */
public class Catalogue {

    private final List<Livre> livres = new ArrayList<>();

    public void ajouter(Livre livre) {
        livres.add(livre);
    }

    public List<Livre> livres() {
        return List.copyOf(livres);
    }
}
