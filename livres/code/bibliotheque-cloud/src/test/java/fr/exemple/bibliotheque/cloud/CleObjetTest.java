package fr.exemple.bibliotheque.cloud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CleObjetTest {

    @Test
    void cleLivreRangeParIsbn() {
        assertEquals("livres/9780000000042.json", CleObjet.livre("9780000000042"));
    }

    @Test
    void cleEmpruntRangeParIdentifiant() {
        assertEquals("retours/E-001.json", CleObjet.emprunt("E-001"));
    }

    @Test
    void isbnAvecTiretsEstNormalise() {
        assertEquals("9780000000042", CleObjet.chiffres("978-0000-000042"));
        assertEquals("9780000000042", CleObjet.chiffres("978 0000 000042"));
    }

    @Test
    void isbnInvalideRefuse() {
        assertThrows(IllegalArgumentException.class, () -> CleObjet.livre("42"));
        assertThrows(IllegalArgumentException.class, () -> CleObjet.chiffres("97800000000AB"));
    }

    @Test
    void prefixeGenreEnMinuscules() {
        assertEquals("genres/fantasy/", CleObjet.prefixeGenre("Fantasy".toLowerCase()));
        assertThrows(IllegalArgumentException.class, () -> CleObjet.prefixeGenre("Science Fiction"));
    }
}
