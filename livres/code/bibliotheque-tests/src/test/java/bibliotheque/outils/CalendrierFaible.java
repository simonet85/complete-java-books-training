package bibliotheque.outils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Une suite volontairement incomplète, pour montrer ce que PIT voit et ce qui lui échappe. */
class CalendrierFaible {

    @Test
    void dateRetourNormale() {
        assertEquals(LocalDate.of(2026, 12, 28),
                Calendrier.dateRetour(LocalDate.of(2026, 12, 7), 21));
    }

    @Test
    void retardPositif() {
        assertEquals(5, Calendrier.joursDeRetard(
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15)));
    }
}
