package bibliotheque.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bibliotheque.outils.Calendrier;
import java.time.LocalDate;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.time.api.constraints.DateRange;
import net.jqwik.api.constraints.IntRange;

/** Une propriété volontairement fausse : jqwik cherche et réduit un contre-exemple. */
class ProprieteFausse {

    @Property(seed = "20260101")
    void laDateDeRetourNeBougeJamais(
            @ForAll @DateRange(min = "2026-01-01", max = "2027-12-31") LocalDate debut,
            @ForAll @IntRange(min = 1, max = 30) int jours) {
        assertEquals(debut.plusDays(jours), Calendrier.dateRetour(debut, jours),
                "début=" + debut + ", jours=" + jours);
    }
}
