package fr.exemple.bibliotheque.patterns.adaptateur;

import fr.exemple.bibliotheque.patterns.domaine.Livre;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CatalogueEnMemoire implements SourceLivres {

    private final Map<String, Livre> livres = new LinkedHashMap<>();

    public CatalogueEnMemoire() {
        this(List.of());
    }

    public CatalogueEnMemoire(List<Livre> livres) {
        livres.forEach(this::ajouter);
    }

    public void ajouter(Livre livre) {
        livres.put(livre.isbn(), livre);
    }

    @Override
    public Optional<Livre> parIsbn(String isbn) {
        return Optional.ofNullable(livres.get(isbn));
    }

    @Override
    public List<Livre> tous() {
        return List.copyOf(livres.values());
    }

    public int taille() {
        return livres.size();
    }
}
