package fr.exemple.bibliotheque.patterns.domaine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Le dépôt en mémoire des emprunts. */
public final class Emprunts {

    private final Map<String, Emprunt> parId = new LinkedHashMap<>();

    public void ajouter(Emprunt emprunt) {
        if (parId.putIfAbsent(emprunt.id(), emprunt) != null) {
            throw new IllegalArgumentException("emprunt déjà présent : " + emprunt.id());
        }
    }

    public Optional<Emprunt> parId(String id) {
        return Optional.ofNullable(parId.get(id));
    }

    public Emprunt exiger(String id) {
        return parId(id).orElseThrow(() -> new IllegalArgumentException("emprunt absent : " + id));
    }

    public List<Emprunt> tous() {
        return List.copyOf(parId.values());
    }

    public List<Emprunt> actifs() {
        return parId.values().stream().filter(e -> !e.estRendu()).toList();
    }

    public List<Emprunt> actifsDuMembre(String idMembre) {
        List<Emprunt> resultat = new ArrayList<>();
        for (Emprunt emprunt : parId.values()) {
            if (!emprunt.estRendu() && emprunt.membre().id().equals(idMembre)) {
                resultat.add(emprunt);
            }
        }
        return List.copyOf(resultat);
    }

    public boolean estEmprunte(String isbn) {
        return parId.values().stream()
                .anyMatch(e -> !e.estRendu() && e.livre().isbn().equals(isbn));
    }

    public void retirer(String id) {
        if (parId.remove(id) == null) {
            throw new IllegalArgumentException("emprunt absent : " + id);
        }
    }

    public int taille() {
        return parId.size();
    }
}
