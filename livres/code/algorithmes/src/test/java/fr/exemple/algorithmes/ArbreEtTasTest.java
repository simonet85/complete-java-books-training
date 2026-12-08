package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ArbreEtTasTest {
    @Test
    void parcoursInfixeDonneLOrdreCroissant() {
        ArbreBinaireRecherche<Integer> arbre = new ArbreBinaireRecherche<>();
        for (int valeur : List.of(8, 3, 10, 1, 6, 14, 4, 7, 13)) {
            arbre.inserer(valeur);
        }
        assertEquals(List.of(1, 3, 4, 6, 7, 8, 10, 13, 14), arbre.parcoursInfixe());
        assertTrue(arbre.contient(6));
        assertFalse(arbre.contient(9));
        assertEquals(4, arbre.hauteur());
        assertEquals(9, arbre.taille());
    }

    @Test
    void unArbreTrieEstUneListeDeguisée() {
        ArbreBinaireRecherche<Integer> arbre = new ArbreBinaireRecherche<>();
        for (int i = 1; i <= 1000; i++) {
            arbre.inserer(i);
        }
        assertEquals(1000, arbre.hauteur());
    }

    @Test
    void unMelangeDonneUnArbrePlusBas() {
        List<Integer> valeurs = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            valeurs.add(i);
        }
        Collections.shuffle(valeurs, new Random(42));
        ArbreBinaireRecherche<Integer> arbre = new ArbreBinaireRecherche<>();
        for (int valeur : valeurs) {
            arbre.inserer(valeur);
        }
        assertTrue(arbre.hauteur() < 30);
        assertEquals(valeurs.size(), arbre.taille());
    }

    @Test
    void lesDoublonsNeChangentPasLaTaille() {
        ArbreBinaireRecherche<Integer> arbre = new ArbreBinaireRecherche<>();
        arbre.inserer(2);
        arbre.inserer(2);
        assertEquals(1, arbre.taille());
    }

    @Test
    void leTasRendLesValeursCroissantes() {
        TasMin tas = new TasMin();
        for (int valeur : List.of(7, 3, 9, 1, 5, 2)) {
            tas.ajouter(valeur);
        }
        assertEquals(1, tas.sommet());
        List<Integer> sorties = new ArrayList<>();
        while (!tas.estVide()) {
            sorties.add(tas.extraireMin());
        }
        assertEquals(List.of(1, 2, 3, 5, 7, 9), sorties);
    }
}
