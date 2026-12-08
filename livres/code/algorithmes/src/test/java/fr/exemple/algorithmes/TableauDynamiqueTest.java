package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableauDynamiqueTest {
    @Test
    void granditEtConserveLesElements() {
        TableauDynamique<String> tableau = new TableauDynamique<>(2);
        tableau.ajouter("a");
        tableau.ajouter("b");
        tableau.ajouter("c");
        assertEquals(3, tableau.taille());
        assertEquals(4, tableau.capacite());
        assertEquals("b", tableau.obtenir(1));
    }

    @Test
    void supprimeEtDecale() {
        TableauDynamique<Integer> tableau = new TableauDynamique<>();
        for (int i = 1; i <= 5; i++) {
            tableau.ajouter(i);
        }
        assertEquals(2, tableau.supprimer(1));
        assertEquals("[1, 3, 4, 5]", tableau.toString());
        assertFalse(tableau.contient(2));
        assertTrue(tableau.contient(5));
    }

    @Test
    void refuseUnIndiceHorsBornes() {
        TableauDynamique<String> tableau = new TableauDynamique<>();
        assertThrows(IndexOutOfBoundsException.class, () -> tableau.obtenir(0));
    }
}
