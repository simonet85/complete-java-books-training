package bibliotheque.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class ConditionsTest {

    @Test
    void seulementSurJava17OuPlus() {
        assumeTrue(Runtime.version().feature() >= 17, "Java 17 requis");
        assertEquals(17, Runtime.version().feature() >= 17 ? 17 : 0);
    }

    @Test
    void uneHypotheseFausseAbandonneLeTest() {
        assumeTrue(false, "hypothèse volontairement fausse");
        throw new AssertionError("cette ligne ne s'exécute jamais");
    }

    @Test
    @Disabled("démonstration : un test en attente d'implémentation")
    void pasEncoreImplemente() {
        throw new AssertionError("jamais exécuté");
    }
}
