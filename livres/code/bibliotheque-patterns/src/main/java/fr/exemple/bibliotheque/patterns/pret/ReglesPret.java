package fr.exemple.bibliotheque.patterns.pret;

import fr.exemple.bibliotheque.patterns.domaine.CategorieAdherent;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.util.EnumMap;
import java.util.Map;

/** Fabrique simple des stratégies : le seul endroit qui connaît les trois classes. */
public final class ReglesPret {

    private static final Map<CategorieAdherent, ReglePret> REGLES =
            new EnumMap<>(CategorieAdherent.class);

    static {
        REGLES.put(CategorieAdherent.ADULTE, new RegleAdulte());
        REGLES.put(CategorieAdherent.ETUDIANT, new RegleEtudiant());
        REGLES.put(CategorieAdherent.SENIOR, new RegleSenior());
    }

    private ReglesPret() {
    }

    public static ReglePret pour(Membre membre) {
        return pour(membre.categorie());
    }

    public static ReglePret pour(CategorieAdherent categorie) {
        ReglePret regle = REGLES.get(categorie);
        if (regle == null) {
            throw new IllegalArgumentException("catégorie sans règle : " + categorie);
        }
        return regle;
    }
}
