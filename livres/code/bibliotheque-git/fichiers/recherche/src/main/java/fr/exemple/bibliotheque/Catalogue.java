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

    /** Les livres d'un auteur, dans l'ordre d'ajout. */
    public List<Livre> parAuteur(String auteur) {
        return livres.stream().filter(l -> l.auteur().equals(auteur)).toList();
    }
}
