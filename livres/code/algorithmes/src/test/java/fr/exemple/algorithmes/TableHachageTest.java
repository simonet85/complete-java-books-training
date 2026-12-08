package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableHachageTest {
    @Test
    void retrouveCentClesEtCompteLesCollisions() {
        TableHachage<String, Integer> table = new TableHachage<>(16);
        for (int i = 0; i < 100; i++) {
            table.put("L-" + i, i);
        }
        assertEquals(100, table.taille());
        assertEquals(42, table.obtenir("L-42"));
        assertTrue(table.collisions() > 0);
        assertTrue(table.plusLongueChaine() >= 6);
    }

    @Test
    void remplaceSansAugmenterLaTaille() {
        TableHachage<String, Integer> table = new TableHachage<>(8);
        table.put("roman", 1);
        table.put("roman", 2);
        assertEquals(1, table.taille());
        assertEquals(2, table.obtenir("roman"));
    }

    @Test
    void cleAbsenteRendNull() {
        TableHachage<String, String> table = new TableHachage<>(4);
        assertNull(table.obtenir("inconnue"));
        assertFalse(table.contientCle("inconnue"));
    }
}
