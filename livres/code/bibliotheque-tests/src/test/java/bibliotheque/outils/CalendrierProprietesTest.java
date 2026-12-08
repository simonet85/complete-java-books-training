package bibliotheque.outils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.time.api.constraints.DateRange;
import net.jqwik.api.constraints.IntRange;

class CalendrierProprietesTest {

    @Property
    void laDateDeRetourNEstJamaisUnDimanche(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate debut,
            @ForAll @IntRange(min = 1, max = 30) int jours) {
        assertNotEquals(DayOfWeek.SUNDAY, Calendrier.dateRetour(debut, jours).getDayOfWeek());
    }

    @Property
    void laDateDeRetourSEcarteDAuPlusUnJour(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate debut,
            @ForAll @IntRange(min = 1, max = 30) int jours) {
        long ecart = ChronoUnit.DAYS.between(debut.plusDays(jours),
                Calendrier.dateRetour(debut, jours));
        assertTrue(ecart == 0 || ecart == 1, "écart observé : " + ecart);
    }

    @Property
    void leRetardNEstJamaisNegatif(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate fin,
            @ForAll @IntRange(min = -30, max = 30) int decalage) {
        assertTrue(Calendrier.joursDeRetard(fin, fin.plusDays(decalage)) >= 0);
    }

    @Property
    void leRetardEstNulSiLeRetourEstALaDateOuAvant(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate fin,
            @ForAll @IntRange(min = -30, max = 0) int decalage) {
        assertEquals(0, Calendrier.joursDeRetard(fin, fin.plusDays(decalage)));
    }

    @Property
    void chaqueJourAUnHoraire(@ForAll DayOfWeek jour) {
        assertFalse(Calendrier.horaires(jour).isBlank());
    }
}
