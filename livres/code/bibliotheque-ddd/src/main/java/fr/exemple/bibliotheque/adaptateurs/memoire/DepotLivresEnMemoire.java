package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.DepotLivres;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import fr.exemple.bibliotheque.domaine.livre.Livre;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DepotLivresEnMemoire implements DepotLivres {

    private final Map<Isbn, Livre> donnees = new LinkedHashMap<>();

    @Override
    public void enregistrer(Livre livre) {
        donnees.put(livre.isbn(), livre);
    }

    @Override
    public Optional<Livre> parIsbn(Isbn isbn) {
        return Optional.ofNullable(donnees.get(isbn));
    }

    @Override
    public Optional<Livre> parIsbnVerrouille(Isbn isbn) {
        return parIsbn(isbn);
    }

    @Override
    public List<Livre> tous() {
        return donnees.values().stream()
                .sorted(Comparator.comparing(livre -> livre.isbn().valeur()))
                .toList();
    }
}
