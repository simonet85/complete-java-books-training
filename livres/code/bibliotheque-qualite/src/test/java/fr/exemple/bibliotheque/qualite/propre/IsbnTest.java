package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IsbnTest {

    @Test
    void normaliseLesTiretsEtEspaces() {
        assertEquals("9782070413119", Isbn.depuis("978-2-07-041311-9").valeur());
        assertEquals("9782070413119", Isbn.depuis(" 978 2070413119 ").valeur());
    }

    @Test
    void refuseUneLongueurIncorrecte() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("97820704131"));
    }

    @Test
    void refuseUnPrefixeInconnu() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("1234567890123"));
    }

    @Test
    void refuseUnCaractereNonNumerique() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis("97820704131X9"));
    }

    @Test
    void refuseNull() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.depuis(null));
        assertThrows(NullPointerException.class, () -> new Isbn(null));
    }

    @Test
    void afficheLaValeurNormalisee() {
        assertEquals("9782070413119", Isbn.depuis("9782070413119").toString());
    }
}
