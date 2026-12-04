package bibliotheque.domaine;

import bibliotheque.validation.Longueur;
import bibliotheque.validation.Obligatoire;

/** Un livre du catalogue : données fixes, donc un record (chapitre 6). */
public record Livre(
        @Obligatoire String isbn,
        @Obligatoire @Longueur(max = 200) String titre,
        @Obligatoire String auteur,
        String genre,
        int annee) implements Identifiable<String> {

    @Override
    public String getId() {
        return isbn;
    }
}
