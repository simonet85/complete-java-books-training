package fr.exemple.bibliotheque.livre;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Le catalogue, en mémoire pour l'instant (chapitre 2). La base de données arrive au chapitre 4. */
@ApplicationScoped
public class CatalogueEnMemoire {

    private final Map<String, LivreDto> livres = new ConcurrentHashMap<>();

    public List<LivreDto> tous() {
        return livres.values().stream().sorted(Comparator.comparing(LivreDto::titre)).toList();
    }

    public Optional<LivreDto> trouver(String isbn) {
        return Optional.ofNullable(livres.get(isbn));
    }

    public boolean existe(String isbn) {
        return livres.containsKey(isbn);
    }

    public void sauver(LivreDto livre) {
        livres.put(livre.isbn(), livre);
    }

    public boolean supprimer(String isbn) {
        return livres.remove(isbn) != null;
    }
}
