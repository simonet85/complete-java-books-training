package fr.exemple.bibliotheque.domaine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Catalogue {

    private final Map<Isbn, Livre> livres = new LinkedHashMap<>();

    public void ajouter(Livre livre) {
        if (livres.containsKey(livre.isbn())) {
            throw new IllegalArgumentException("ISBN deja catalogue : " + livre.isbn());
        }
        livres.put(livre.isbn(), livre);
    }

    public Optional<Livre> trouver(Isbn isbn) {
        return Optional.ofNullable(livres.get(isbn));
    }

    public int taille() {
        return livres.size();
    }

    public List<Livre> parCategorie(Categorie categorie) {
        return livres.values().stream()
                .filter(livre -> livre.categorie() == categorie)
                .toList();
    }

    public List<Livre> tous() {
        return List.copyOf(livres.values());
    }
}
