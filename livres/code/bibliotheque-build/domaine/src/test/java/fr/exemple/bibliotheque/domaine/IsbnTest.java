package fr.exemple.bibliotheque.domaine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IsbnTest {

    @Test
    void accepteUnIsbn13Valide() {
        Isbn isbn = Isbn.depuis("9782070413119");
        assertEquals("9782070413119", isbn.valeur());
    }

    @Test
    void ignoreTiretsEtEspaces() {
        assertEquals(Isbn.depuis("9782070413119"), Isbn.depuis("978-2-07-041311-9"));
    }

    @Test
    void refuseUneLongueurIncorrecte() {
        IllegalArgumentException erreur =
                assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("978207041311"));
        assertEquals("ISBN attendu sur 13 chiffres : 978207041311", erreur.getMessage());
    }

    @Test
    void refuseUnCaractereNonNumerique() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("97820704131X9"));
    }

    @Test
    void refuseUnPrefixeInconnu() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("1234567890123"));
    }

    @Test
    void refuseNull() {
        assertThrows(NullPointerException.class, () -> Isbn.depuis(null));
    }
}
