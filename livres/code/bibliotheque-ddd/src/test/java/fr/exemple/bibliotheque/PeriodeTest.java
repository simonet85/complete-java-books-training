package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.emprunt.Periode;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PeriodeTest {

    @Test
    void vingtEtUnJoursPlusTard() {
        Periode periode = Periode.de(LocalDate.of(2026, 12, 7), 21);
        assertEquals(LocalDate.of(2026, 12, 28), periode.finPrevue());
    }

    @Test
    void unDimancheEstDecaleAuLundi() {
        Periode periode = Periode.de(LocalDate.of(2026, 12, 6), 21);
        assertEquals(LocalDate.of(2026, 12, 28), periode.finPrevue());
    }

    @Test
    void refuseUneFinAvantLeDebut() {
        assertThrows(RegleMetierException.class, () ->
                new Periode(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 6)));
    }

    @Test
    void refuseUneDureeNulleOuNegative() {
        assertThrows(RegleMetierException.class, () -> Periode.de(LocalDate.of(2026, 12, 7), 0));
        assertThrows(RegleMetierException.class, () -> Periode.de(LocalDate.of(2026, 12, 7), -1));
    }
}
