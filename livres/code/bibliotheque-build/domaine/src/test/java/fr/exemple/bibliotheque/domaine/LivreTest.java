package fr.exemple.bibliotheque.domaine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LivreTest {

    private static final Isbn ISBN = Isbn.depuis("9782070413119");

    @Test
    void nettoieLeTitre() {
        Livre livre = new Livre(ISBN, "  Le Petit Prince  ", Categorie.ROMAN);
        assertEquals("Le Petit Prince", livre.titre());
    }

    @Test
    void appliqueLaDureeDeLaCategorie() {
        assertEquals(21, new Livre(ISBN, "Roman", Categorie.ROMAN).dureePretJours());
        assertEquals(14, new Livre(ISBN, "Essai", Categorie.ESSAI).dureePretJours());
        assertEquals(7, new Livre(ISBN, "BD", Categorie.BD).dureePretJours());
    }

    @Test
    void refuseUnTitreVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, "   ", Categorie.ROMAN));
    }

    @Test
    void refuseUneCategorieAbsente() {
        assertThrows(NullPointerException.class,
                () -> new Livre(ISBN, "Titre", null));
    }
}
