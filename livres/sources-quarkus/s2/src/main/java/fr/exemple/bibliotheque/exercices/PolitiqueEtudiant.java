package fr.exemple.bibliotheque.exercices;

import fr.exemple.bibliotheque.emprunt.PolitiqueRetard;
import io.smallrye.common.annotation.Identifier;
import jakarta.enterprise.context.ApplicationScoped;

/** Chapitre 3, exercice 2 : une seconde implémentation, distinguée par un qualificateur. */
@ApplicationScoped
@Identifier("etudiant")
public class PolitiqueEtudiant implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return Math.min(joursDeRetard * 0.20, 5.0);
    }
}
