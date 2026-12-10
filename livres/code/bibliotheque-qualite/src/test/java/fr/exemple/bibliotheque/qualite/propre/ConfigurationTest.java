package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConfigurationTest {

    @Test
    void verifieUnSecretAbsentDuCode() {
        Configuration configuration = new Configuration("jeton-de-test");
        assertTrue(configuration.verifier("jeton-de-test"));
        assertFalse(configuration.verifier("autre"));
    }

    @Test
    void refuseUnSecretVide() {
        assertThrows(IllegalArgumentException.class, () -> new Configuration(" "));
        assertThrows(IllegalArgumentException.class, () -> new Configuration(null));
    }

    @Test
    void nommeLaVariableAttendue() {
        assertEquals("BIBLIO_MOT_DE_PASSE", Configuration.VARIABLE_MOT_DE_PASSE);
    }
}
