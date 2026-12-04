package bibliotheque.outils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.DayOfWeek;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalendrierTest {

    @Test
    @DisplayName("Un emprunt de 21 jours le lundi 7 décembre 2026 se rend le lundi 28")
    void dateRetourNormale() {
        LocalDate debut = LocalDate.of(2026, 12, 7);
        assertEquals(LocalDate.of(2026, 12, 28), Calendrier.dateRetour(debut, 21));
    }

    @Test
    void dateRetourDecaleeSiDimanche() {
        LocalDate debut = LocalDate.of(2026, 12, 6);            // un dimanche
        // 6 + 14 = 20 décembre, un dimanche -> lundi 21
        assertEquals(LocalDate.of(2026, 12, 21), Calendrier.dateRetour(debut, 14));
    }

    @Test
    void joursDeRetard() {
        LocalDate fin = LocalDate.of(2026, 12, 10);
        assertEquals(0, Calendrier.joursDeRetard(fin, LocalDate.of(2026, 12, 9)));
        assertEquals(5, Calendrier.joursDeRetard(fin, LocalDate.of(2026, 12, 15)));
    }

    @Test
    void horaires() {
        assertEquals("fermé", Calendrier.horaires(DayOfWeek.SUNDAY));
        assertEquals("9h-13h", Calendrier.horaires(DayOfWeek.SATURDAY));
        assertEquals("9h-18h", Calendrier.horaires(DayOfWeek.WEDNESDAY));
    }
}
