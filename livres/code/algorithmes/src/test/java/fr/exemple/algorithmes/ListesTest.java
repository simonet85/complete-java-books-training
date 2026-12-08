package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ListesTest {
    @Test
    void listeChaineeConserveLOrdre() {
        ListeChainee<String> liste = new ListeChainee<>();
        liste.ajouterEnQueue("a");
        liste.ajouterEnQueue("b");
        liste.ajouterEnTete("z");
        assertEquals("[z, a, b]", liste.toString());
        assertEquals("a", liste.obtenir(1));
        assertEquals("z", liste.supprimerEnTete());
        assertEquals(2, liste.taille());
    }

    @Test
    void pileEstLifo() {
        PileTableau<Integer> pile = new PileTableau<>();
        pile.empiler(1);
        pile.empiler(2);
        pile.empiler(3);
        assertEquals(3, pile.sommet());
        assertEquals(3, pile.depiler());
        assertEquals(2, pile.depiler());
        assertEquals(1, pile.taille());
        assertThrows(IllegalStateException.class, () -> {
            pile.depiler();
            pile.depiler();
        });
    }

    @Test
    void fileEstFifoEtTourne() {
        FileCirculaire<Integer> file = new FileCirculaire<>();
        file.enfiler(1);
        file.enfiler(2);
        file.enfiler(3);
        file.enfiler(4);
        assertEquals(1, file.defiler());
        assertEquals(2, file.defiler());
        file.enfiler(5);
        file.enfiler(6);
        assertEquals(4, file.capacite());
        assertEquals(3, file.tete());
        assertEquals(3, file.defiler());
        assertEquals(4, file.defiler());
        assertEquals(5, file.defiler());
        assertEquals(6, file.defiler());
        assertTrue(file.estVide());
    }
}
