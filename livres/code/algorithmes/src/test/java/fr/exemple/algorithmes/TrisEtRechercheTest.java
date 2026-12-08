package fr.exemple.algorithmes;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TrisEtRechercheTest {
    @Test
    void lesQuatreTrisTriesLeMemeTableau() {
        int[] base = new Random(7).ints(500, 0, 1000).toArray();
        for (String algorithme : new String[]{"insertion", "sélection", "fusion", "rapide"}) {
            int[] copie = base.clone();
            Compteur compteur = new Compteur();
            switch (algorithme) {
                case "insertion" -> Tris.insertion(copie, compteur);
                case "sélection" -> Tris.selection(copie, compteur);
                case "fusion" -> Tris.fusion(copie, compteur);
                case "rapide" -> Tris.rapide(copie, compteur);
                default -> fail(algorithme);
            }
            assertTrue(Tris.estTrie(copie), algorithme);
        }
    }

    @Test
    void fusionCompareMoinsQueInsertion() {
        int[] base = new Random(42).ints(2000, 0, 1_000_000).toArray();
        int[] pourInsertion = base.clone();
        int[] pourFusion = base.clone();
        Compteur insertion = new Compteur();
        Compteur fusion = new Compteur();
        Tris.insertion(pourInsertion, insertion);
        Tris.fusion(pourFusion, fusion);
        assertTrue(fusion.comparaisons() < insertion.comparaisons() / 10);
    }

    @Test
    void rapideTombeDansSonPireCasSurUnTableauTrie() {
        int[] trie = new int[2000];
        for (int i = 0; i < trie.length; i++) {
            trie[i] = i;
        }
        Compteur fusion = new Compteur();
        Compteur rapide = new Compteur();
        int[] pourFusion = trie.clone();
        int[] pourRapide = trie.clone();
        Tris.fusion(pourFusion, fusion);
        Tris.rapide(pourRapide, rapide);
        assertTrue(rapide.comparaisons() > fusion.comparaisons() * 100);
    }

    @Test
    void dichotomieCouteVingtComparaisonsPourUnMillion() {
        int[] valeurs = new int[1_000_000];
        for (int i = 0; i < valeurs.length; i++) {
            valeurs[i] = i;
        }
        Compteur lineaire = new Compteur();
        Compteur binaire = new Compteur();
        assertEquals(999_999, Recherche.lineaire(valeurs, 999_999, lineaire));
        assertEquals(999_999, Recherche.binaire(valeurs, 999_999, binaire));
        assertEquals(1_000_000, lineaire.comparaisons());
        assertTrue(binaire.comparaisons() <= 20);
        assertEquals(-1, Recherche.binaire(valeurs, 1_000_005, new Compteur()));
    }
}
