package fr.exemple.bibliotheque.qualite.propre;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Catalogue en memoire : une seule porte d'entree, une liste jamais exposee. */
public final class Catalogue {

    private final List<Livre> livres = new ArrayList<>();

    public void ajouter(Livre livre) {
        Objects.requireNonNull(livre, "livre");
        if (contient(livre.isbn())) {
            throw new IllegalArgumentException("Livre deja present : " + livre.isbn());
        }
        livres.add(livre);
    }

    public Optional<Livre> trouver(Isbn isbn) {
        return livres.stream().filter(livre -> livre.isbn().equals(isbn)).findFirst();
    }

    public boolean contient(Isbn isbn) {
        return trouver(isbn).isPresent();
    }

    public List<Livre> tous() {
        return List.copyOf(livres);
    }

    public int taille() {
        return livres.size();
    }
}
