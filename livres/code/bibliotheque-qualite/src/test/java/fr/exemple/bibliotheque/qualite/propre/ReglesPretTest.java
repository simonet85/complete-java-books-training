package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReglesPretTest {

    private static final Isbn ISBN = Isbn.depuis("9782070413119");
    private static final LocalDate DEBUT = LocalDate.of(2026, 12, 7);
    private final ReglesPret regles = new ReglesPret();

    @Test
    void appliqueLaDureeDeChaqueCategorie() {
        assertEquals(21, Categorie.ROMAN.dureePretJours());
        assertEquals(14, Categorie.ESSAI.dureePretJours());
        assertEquals(7, Categorie.BANDE_DESSINEE.dureePretJours());
    }

    @Test
    void calculeLEcheance() {
        Emprunt emprunt = regles.preparer(ISBN, "ada", Categorie.ROMAN, DEBUT);
        assertEquals(DEBUT.plusDays(21), emprunt.echeance());
        assertEquals("ada", emprunt.membre());
        assertEquals(Categorie.ROMAN, emprunt.categorie());
    }

    @Test
    void detecteLeRetard() {
        Emprunt emprunt = regles.preparer(ISBN, "ada", Categorie.BANDE_DESSINEE, DEBUT);
        assertFalse(emprunt.enRetard(DEBUT.plusDays(7)));
        assertTrue(emprunt.enRetard(DEBUT.plusDays(8)));
    }

    @Test
    void amendeNulleSansRetard() {
        assertEquals(0.0, regles.amende(0), 0.0001);
        assertEquals(0.0, regles.amende(-3), 0.0001);
    }

    @Test
    void amendeProportionnellePuisPlafonnee() {
        assertEquals(1.5, regles.amende(10), 0.0001);
        assertEquals(15.0, regles.amende(200), 0.0001);
    }

    @Test
    void refuseLesArgumentsAbsents() {
        assertThrows(NullPointerException.class,
                () -> regles.preparer(null, "ada", Categorie.ROMAN, DEBUT));
        assertThrows(NullPointerException.class,
                () -> regles.preparer(ISBN, "ada", null, DEBUT));
        assertThrows(NullPointerException.class,
                () -> regles.preparer(ISBN, "ada", Categorie.ROMAN, null));
        assertThrows(IllegalArgumentException.class,
                () -> regles.preparer(ISBN, " ", Categorie.ROMAN, DEBUT));
        assertThrows(IllegalArgumentException.class,
                () -> regles.preparer(ISBN, null, Categorie.ROMAN, DEBUT));
    }

    @Test
    void retrouveUneCategorieParSonCode() {
        assertEquals(Categorie.ROMAN, Categorie.depuis("roman"));
        assertEquals(Categorie.ESSAI, Categorie.depuis("essai"));
        assertEquals(Categorie.BANDE_DESSINEE, Categorie.depuis("bd"));
        assertEquals("roman", Categorie.ROMAN.code());
        assertThrows(IllegalArgumentException.class, () -> Categorie.depuis("poesie"));
    }
}
