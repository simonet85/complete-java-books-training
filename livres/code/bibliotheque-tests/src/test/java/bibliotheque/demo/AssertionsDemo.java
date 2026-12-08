package bibliotheque.demo;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import bibliotheque.domaine.Livre;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Deux échecs volontaires : le script capture les messages réels de JUnit. */
class AssertionsDemo {

    @Test
    void assertAllRassembleLesEchecs() {
        Livre livre = new Livre("111", "Germinal", "Zola", "roman", 1885);
        assertAll("livre",
                () -> assertEquals("Candide", livre.titre(), "titre attendu"),
                () -> assertEquals(1900, livre.annee(), "année attendue"));
    }

    @Test
    void unDelaiTropCourtEchoue() {
        assertTimeoutPreemptively(Duration.ofMillis(50), () -> Thread.sleep(200));
    }
}
