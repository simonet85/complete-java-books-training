package fr.exemple.bibliotheque.emprunts;

/** Chapitre 6, exercice 1 : une nouvelle politique, sans modifier le code existant (OCP). */
public class PolitiqueEtudiant implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return Math.min(joursDeRetard * 0.20, 5.0);
    }
}
