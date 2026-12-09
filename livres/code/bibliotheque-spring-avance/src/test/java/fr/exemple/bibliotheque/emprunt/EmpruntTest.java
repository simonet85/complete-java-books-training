package fr.exemple.bibliotheque.emprunt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import fr.exemple.bibliotheque.commun.RegleMetierException;

class EmpruntTest {

    @Test
    void calculeLaFinPrevueEtLeRetard() {
        Emprunt emprunt = Emprunt.ouvrir("9782221256107", "A-001", LocalDate.of(2026, 11, 20), 21);

        assertEquals(LocalDate.of(2026, 12, 11), emprunt.getFinPrevue());
        assertEquals(0, emprunt.joursRetard(LocalDate.of(2026, 12, 11)));
        assertEquals(9, emprunt.joursRetard(LocalDate.of(2026, 12, 20)));
        assertTrue(emprunt.enCours());
    }

    @Test
    void refuseUnRetourAvantLeDebut() {
        Emprunt emprunt = Emprunt.ouvrir("9782221256107", "A-001", LocalDate.of(2026, 11, 20), 21);

        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> emprunt.rendre(LocalDate.of(2026, 11, 19)));

        assertEquals("PERIODE_INVALIDE", erreur.getCode());
    }

    @Test
    void refuseUnDoubleRetour() {
        Emprunt emprunt = Emprunt.ouvrir("9782221256107", "A-001", LocalDate.of(2026, 11, 20), 21);
        emprunt.rendre(LocalDate.of(2026, 12, 15));

        RegleMetierException erreur = assertThrows(RegleMetierException.class,
                () -> emprunt.rendre(LocalDate.of(2026, 12, 16)));

        assertEquals("DEJA_RENDU", erreur.getCode());
        assertFalse(emprunt.enCours());
        assertEquals(4, emprunt.joursRetard(LocalDate.of(2026, 12, 20)));
    }
}
