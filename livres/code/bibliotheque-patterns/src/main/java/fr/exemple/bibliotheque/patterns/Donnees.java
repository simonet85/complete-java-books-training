package fr.exemple.bibliotheque.patterns;

import fr.exemple.bibliotheque.patterns.domaine.CategorieAdherent;
import fr.exemple.bibliotheque.patterns.domaine.Livre;
import fr.exemple.bibliotheque.patterns.domaine.Membre;
import java.time.LocalDate;

/** Le jeu de données commun aux démonstrations et aux tests. */
public final class Donnees {

    public static final LocalDate EMPRUNT = LocalDate.of(2026, 11, 2);
    public static final LocalDate RETOUR_A_TEMPS = LocalDate.of(2026, 11, 20);
    public static final LocalDate RETOUR_EN_RETARD = LocalDate.of(2026, 11, 27);

    private Donnees() {
    }

    public static Livre germinal() {
        return new Livre("9782070412153", "Germinal", "Émile Zola");
    }

    public static Livre candide() {
        return new Livre("9782253004229", "Candide", "Voltaire");
    }

    public static Livre miserables() {
        return new Livre("9782253096337", "Les Misérables", "Victor Hugo");
    }

    public static Livre etranger() {
        return new Livre("9782070360024", "L'Étranger", "Albert Camus");
    }

    public static Membre alice() {
        return new Membre("A-1", "Alice", CategorieAdherent.ADULTE, true);
    }

    public static Membre bilal() {
        return new Membre("A-2", "Bilal", CategorieAdherent.ETUDIANT, true);
    }

    public static Membre chloe() {
        return new Membre("A-3", "Chloé", CategorieAdherent.SENIOR, true);
    }

    public static Membre inactif() {
        return new Membre("A-4", "Diane", CategorieAdherent.ADULTE, false);
    }
}
