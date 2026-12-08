package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IsbnTest {

    @Test
    void normaliseLesTiretsEtLesEspaces() {
        assertEquals("2123456789", new Isbn("2-1234-5678-9").valeur());
        assertEquals("9782123456789", new Isbn("978 2 1234 5678 9").valeur());
    }

    @Test
    void accepteLeXFinalDUnIsbn10() {
        assertEquals("212345678X", new Isbn("2-1234-5678-x").valeur());
    }

    @Test
    void refuseUneLongueurIncorrecte() {
        RegleMetierException e = assertThrows(RegleMetierException.class, () -> new Isbn("123"));
        assertEquals("ISBN_INVALIDE", e.code());
        assertThrows(RegleMetierException.class, () -> new Isbn("978-2-1234-5678-90"));
    }

    @Test
    void deuxEcriuresDifferentesSontEgales() {
        assertEquals(new Isbn("978-2-1234-5678-9"), new Isbn("9782123456789"));
    }
}
