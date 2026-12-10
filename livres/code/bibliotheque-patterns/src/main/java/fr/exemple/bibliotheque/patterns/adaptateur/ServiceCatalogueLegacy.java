package fr.exemple.bibliotheque.patterns.adaptateur;

import java.util.ArrayList;
import java.util.List;

/**
 * L'ancien service, volontairement pénible : il stocke des lignes « isbn|titre|auteur »
 * et lève sa propre exception quand l'ISBN est absent.
 */
public final class ServiceCatalogueLegacy {

    private final List<String> lignes = new ArrayList<>();

    public void enregistrer(String ligne) {
        lignes.add(ligne);
    }

    public String chercher(String isbn) {
        return lignes.stream()
                .filter(l -> l.startsWith(isbn + "|"))
                .findFirst()
                .orElseThrow(() -> new CatalogueLegacyException(
                        "ISBN absent du catalogue : " + isbn));
    }

    public List<String> lignes() {
        return List.copyOf(lignes);
    }
}
