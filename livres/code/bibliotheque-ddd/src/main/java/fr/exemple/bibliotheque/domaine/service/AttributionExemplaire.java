package fr.exemple.bibliotheque.domaine.service;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.livre.Livre;

import java.util.Set;

/** Choisit le premier exemplaire libre d'un livre. */
public final class AttributionExemplaire {

    public int premierLibre(Livre livre, Set<Integer> exemplairesEmpruntes) {
        for (int numero = 1; numero <= livre.exemplaires(); numero++) {
            if (!exemplairesEmpruntes.contains(numero)) {
                return numero;
            }
        }
        throw new RegleMetierException("AUCUN_EXEMPLAIRE",
                "aucun exemplaire libre pour " + livre.titre());
    }
}
