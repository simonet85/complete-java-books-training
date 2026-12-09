package fr.exemple.bibliotheque.cloud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmpruntTest {

    @Test
    void jsonVaEtVient() throws Exception {
        Emprunt emprunt = Generateur.emprunt("E-001", "9780000000042", "A-900");
        Emprunt relu = Json.MAPPER.readValue(Json.ecrire(emprunt), Emprunt.class);
        assertEquals(emprunt, relu);
    }

    @Test
    void cleObjetEtCleTraitement() {
        Emprunt emprunt = Generateur.emprunt("E-900", "9780000000042", "A-900");
        assertEquals("retours/E-900.json", emprunt.cleObjet());
        assertEquals("E-900#2026-12-09T10:00:00Z", emprunt.cleTraitement());
    }

    @Test
    void identifiantsInvalidesRefuses() {
        assertThrows(IllegalArgumentException.class,
                () -> new Emprunt("900", "9780000000042", "A-900", "2026-12-09T10:00:00Z"));
        assertThrows(IllegalArgumentException.class,
                () -> new Emprunt("E-900", "42", "A-900", "2026-12-09T10:00:00Z"));
    }
}
