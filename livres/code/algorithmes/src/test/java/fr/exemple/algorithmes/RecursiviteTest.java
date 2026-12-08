package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecursiviteTest {
    @Test
    void factorielle() {
        assertEquals(1, Recursivite.factorielle(0));
        assertEquals(3_628_800, Recursivite.factorielle(10));
        assertThrows(IllegalArgumentException.class, () -> Recursivite.factorielle(-1));
    }

    @Test
    void memoisationDiviseLesAppels() {
        Compteur naif = new Compteur();
        Compteur memo = new Compteur();
        assertEquals(75_025, Recursivite.fibonacciNaif(25, naif));
        assertEquals(75_025, Recursivite.fibonacciMemo(25, memo));
        assertTrue(naif.appels() > 200_000);
        assertEquals(49, memo.appels());
    }

    @Test
    void puissanceRapide() {
        assertEquals(1_073_741_824L, Recursivite.puissance(2, 30));
        assertEquals(1, Recursivite.puissance(7, 0));
        assertEquals(125, Recursivite.puissance(5, 3));
    }
}
