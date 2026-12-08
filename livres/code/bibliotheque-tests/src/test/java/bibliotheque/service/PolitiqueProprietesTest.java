package bibliotheque.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.LongRange;

class PolitiqueProprietesTest {

    @Property
    void laPolitiqueStandardEstLineaire(
            @ForAll @LongRange(min = 0, max = 3650) long jours) {
        assertEquals(jours * 0.5, PolitiqueRetard.STANDARD.penalite(jours), 1e-9);
    }

    @Property
    void laPolitiqueEtudianteResteEntreZeroEtCinq(
            @ForAll @LongRange(min = 0, max = 3650) long jours) {
        double penalite = PolitiqueRetard.ETUDIANT.penalite(jours);
        assertTrue(penalite >= 0 && penalite <= 5.0, "pénalité : " + penalite);
    }

    @Property
    void unePenaliteNEstJamaisNegative(@ForAll @LongRange(min = 0, max = 3650) long jours) {
        assertTrue(PolitiqueRetard.STANDARD.penalite(jours) >= 0);
        assertTrue(PolitiqueRetard.ETUDIANT.penalite(jours) >= 0);
    }
}
