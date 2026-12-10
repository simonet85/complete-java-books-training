package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmpruntBuilderTest {

    @BeforeEach
    void reset() {
        EmpruntBuilder.reinitialiserCompteur();
    }

    @Test
    void appliqueLaDureeDeLaRegleParDefaut() {
        Emprunt emprunt = EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).construire();
        assertEquals(Donnees.EMPRUNT.plusDays(21), emprunt.dateRetourPrevue());
        assertEquals("E-1", emprunt.id());
    }

    @Test
    void accepteUneDureeEtUnIdentifiantSurMesure() {
        Emprunt emprunt = EmpruntBuilder.pour(Donnees.candide(), Donnees.bilal())
                .le(Donnees.EMPRUNT).duree(7).identifiant("E-PROMO").construire();
        assertEquals("E-PROMO", emprunt.id());
        assertEquals(Donnees.EMPRUNT.plusDays(7), emprunt.dateRetourPrevue());
    }

    @Test
    void refuseUnMembreInactif() {
        assertThrows(IllegalStateException.class,
                () -> EmpruntBuilder.pour(Donnees.germinal(), Donnees.inactif())
                        .le(Donnees.EMPRUNT).construire());
    }

    @Test
    void refuseUneDureeNulle() {
        assertThrows(IllegalArgumentException.class,
                () -> EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                        .le(Donnees.EMPRUNT).duree(0).construire());
    }
}
