package bibliotheque.outils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class CalendrierParametreTest {

    @ParameterizedTest(name = "{0} + {1} jours -> {2}")
    @CsvSource({
            "2026-12-07, 21, 2026-12-28",
            "2026-12-06, 14, 2026-12-21",
            "2026-12-05, 1, 2026-12-07",
            "2026-12-08, 5, 2026-12-14",
            "2026-12-09, 6, 2026-12-15"
    })
    void laDateDeRetourSauteLeDimanche(LocalDate debut, int jours, LocalDate attendu) {
        assertEquals(attendu, Calendrier.dateRetour(debut, jours));
    }

    @ParameterizedTest(name = "{0} : {1}")
    @MethodSource("horairesDeLaSemaine")
    void chaqueJourAUnHoraire(DayOfWeek jour, String attendu) {
        assertEquals(attendu, Calendrier.horaires(jour));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> horairesDeLaSemaine() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(DayOfWeek.MONDAY, "9h-18h"),
                org.junit.jupiter.params.provider.Arguments.of(DayOfWeek.WEDNESDAY, "9h-18h"),
                org.junit.jupiter.params.provider.Arguments.of(DayOfWeek.SATURDAY, "9h-13h"),
                org.junit.jupiter.params.provider.Arguments.of(DayOfWeek.SUNDAY, "fermé"));
    }

    @ParameterizedTest
    @EnumSource(value = DayOfWeek.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"SATURDAY", "SUNDAY"})
    void lesJoursOuvresOuvrentTouteLaJournee(DayOfWeek jour) {
        assertEquals("9h-18h", Calendrier.horaires(jour));
    }

    @ParameterizedTest
    @EnumSource(value = DayOfWeek.class, mode = EnumSource.Mode.INCLUDE,
            names = {"SATURDAY", "SUNDAY"})
    void leWeekEndNeTravaillePasTouteLaJournee(DayOfWeek jour) {
        assertNotEquals("9h-18h", Calendrier.horaires(jour));
    }

    @RepeatedTest(value = 3, name = "répétition {currentRepetition}/{totalRepetitions}")
    void laDateDeRetourEstStable() {
        assertEquals(LocalDate.of(2026, 12, 28),
                Calendrier.dateRetour(LocalDate.of(2026, 12, 7), 21));
    }

    @TestFactory
    Stream<DynamicTest> retardsCalcules() {
        record Cas(LocalDate fin, LocalDate retour, long attendu) { }

        return Stream.of(
                        new Cas(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), 0),
                        new Cas(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9), 0),
                        new Cas(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), 1),
                        new Cas(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15), 5))
                .map(cas -> DynamicTest.dynamicTest(
                        "du " + cas.fin() + " au " + cas.retour(),
                        () -> assertEquals(cas.attendu(),
                                Calendrier.joursDeRetard(cas.fin(), cas.retour()))));
    }
}
