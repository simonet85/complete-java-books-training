package bibliotheque.domaine;

import bibliotheque.validation.Longueur;
import bibliotheque.validation.Obligatoire;

public record Membre(
        @Obligatoire Long id,
        @Obligatoire String nom,
        @Longueur(max = 50) String email) implements Identifiable<Long> {

    @Override
    public Long getId() {
        return id;
    }
}
