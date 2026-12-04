package fr.exemple.bibliotheque.emprunt;

import jakarta.enterprise.context.ApplicationScoped;

/** La seule implémentation de PolitiqueRetard : CDI l'injecte partout où l'interface est demandée. */
@ApplicationScoped
public class PolitiqueStandard implements PolitiqueRetard {

    @Override
    public double penalite(long joursDeRetard) {
        return joursDeRetard * 0.50;
    }
}
