package fr.exemple.bibliotheque.emprunts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Principe de substitution de Liskov : toute implémentation doit respecter le contrat
 * de l'interface. Chaque implémentation hérite de ces tests.
 */
abstract class ContratPolitiqueRetard {

    abstract PolitiqueRetard politique();

    @Test
    void pasDeRetardPasDePenalite() {
        assertEquals(0.0, politique().penalite(0));
    }

    @Test
    void jamaisNegativeNiDecroissante() {
        double precedente = 0;
        for (long jours = 0; jours <= 365; jours++) {
            double p = politique().penalite(jours);
            assertTrue(p >= precedente, "décroît à " + jours + " jours");
            precedente = p;
        }
    }
}
