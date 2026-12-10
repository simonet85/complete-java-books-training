package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LivreTest {

    private static final Isbn ISBN = Isbn.depuis("9782070413119");

    @Test
    void construitUnLivreValide() {
        Livre livre = new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN);
        assertEquals("Moby Dick (1851)", livre.resume());
    }

    @Test
    void refuseUnTitreAbsent() {
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, " ", "Herman Melville", 1851, Categorie.ROMAN));
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, null, "Herman Melville", 1851, Categorie.ROMAN));
    }

    @Test
    void refuseUnAuteurAbsent() {
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, "Moby Dick", null, 1851, Categorie.ROMAN));
    }

    @Test
    void refuseUneAnneeHorsBornes() {
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, "Moby Dick", "Herman Melville", 1449, Categorie.ROMAN));
        assertThrows(IllegalArgumentException.class,
                () -> new Livre(ISBN, "Moby Dick", "Herman Melville", 2101, Categorie.ROMAN));
    }

    @Test
    void refuseIsbnOuCategorieNull() {
        assertThrows(NullPointerException.class,
                () -> new Livre(null, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN));
        assertThrows(NullPointerException.class,
                () -> new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, null));
    }
}
