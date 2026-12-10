package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.creation.EmpruntBuilder;
import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmpruntEtatTest {

    private Emprunt emprunt() {
        return EmpruntBuilder.pour(Donnees.germinal(), Donnees.alice())
                .le(Donnees.EMPRUNT).identifiant("E-1").construire();
    }

    @Test
    void commenceEnCours() {
        Emprunt emprunt = emprunt();
        assertEquals("EN_COURS", emprunt.etat());
        assertFalse(emprunt.estRendu());
        assertEquals(0, emprunt.penalite().compareTo(BigDecimal.ZERO));
    }

    @Test
    void neSignalePasUnRetourAvantEcheance() {
        Emprunt emprunt = emprunt();
        emprunt.constater(Donnees.RETOUR_A_TEMPS);
        assertEquals("EN_COURS", emprunt.etat());
        assertFalse(emprunt.estEnRetard(Donnees.RETOUR_A_TEMPS));
    }

    @Test
    void passeEnRetardQuandLEcheanceEstDepassee() {
        Emprunt emprunt = emprunt();
        emprunt.constater(Donnees.RETOUR_EN_RETARD);
        assertEquals("EN_RETARD", emprunt.etat());
        assertTrue(emprunt.estEnRetard(Donnees.RETOUR_EN_RETARD));
        assertEquals(4, emprunt.joursRetard(Donnees.RETOUR_EN_RETARD));
    }

    @Test
    void unRetourATempsNeCouteRien() {
        Emprunt emprunt = emprunt();
        emprunt.rendre(Donnees.RETOUR_A_TEMPS);
        assertEquals("RENDU", emprunt.etat());
        assertEquals(0, emprunt.penalite().compareTo(BigDecimal.ZERO));
        assertEquals(Donnees.RETOUR_A_TEMPS, emprunt.dateRetourEffective());
    }

    @Test
    void unRetourTardifCalculeLaPenalite() {
        Emprunt emprunt = emprunt();
        emprunt.rendre(Donnees.RETOUR_EN_RETARD);
        assertEquals("RENDU", emprunt.etat());
        assertEquals(new BigDecimal("0.60"), emprunt.penalite());
    }

    @Test
    void unSecondRetourEstRefuse() {
        Emprunt emprunt = emprunt();
        emprunt.rendre(Donnees.RETOUR_A_TEMPS);
        assertThrows(IllegalStateException.class,
                () -> emprunt.rendre(Donnees.RETOUR_EN_RETARD));
    }

    @Test
    void unePhotographieRestaureLEtat() {
        Emprunt emprunt = emprunt();
        Emprunt.Instantane avant = emprunt.instantane();
        emprunt.rendre(Donnees.RETOUR_EN_RETARD);
        emprunt.restaurer(avant);
        assertEquals("EN_COURS", emprunt.etat());
        assertNull(emprunt.dateRetourEffective());
        assertEquals(0, emprunt.penalite().compareTo(BigDecimal.ZERO));
    }

    @Test
    void uneEcheanceAvantLeDebutEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Emprunt(
                "E-X", Donnees.germinal(), Donnees.alice(), Donnees.EMPRUNT,
                Donnees.EMPRUNT.minusDays(1), ReglesPret.pour(Donnees.alice())));
    }

    @Test
    void lesJoursDeRetardNeSontJamaisNegatifs() {
        Emprunt emprunt = emprunt();
        assertEquals(0, emprunt.joursRetard(LocalDate.of(2026, 10, 1)));
    }
}
