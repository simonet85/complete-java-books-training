package fr.exemple.bibliotheque.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Categorie;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceEmpruntTest {

    private static final Isbn ISBN_ROMAN = Isbn.depuis("9782070413119");
    private static final Isbn ISBN_BD = Isbn.depuis("9782800123456");

    private ServiceEmprunt service;

    @BeforeEach
    void prepare() {
        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Livre(ISBN_ROMAN, "Le Petit Prince", Categorie.ROMAN));
        catalogue.ajouter(new Livre(ISBN_BD, "Largo Winch", Categorie.BD));
        service = new ServiceEmprunt(catalogue, new ReglesPret());
    }

    @Test
    void empruntDansLesDelais() {
        Emprunt emprunt = service.emprunter(ISBN_ROMAN, 10);
        assertEquals(0, emprunt.joursRetard());
        assertFalse(emprunt.enRetard());
        assertEquals(new BigDecimal("0.00"), emprunt.penalite());
    }

    @Test
    void empruntEnRetardCalculeLaPenalite() {
        Emprunt emprunt = service.emprunter(ISBN_ROMAN, 30);
        assertEquals(9, emprunt.joursRetard());
        assertTrue(emprunt.enRetard());
        assertEquals(new BigDecimal("1.35"), emprunt.penalite());
    }

    @Test
    void laDureeDependDeLaCategorie() {
        Emprunt emprunt = service.emprunter(ISBN_BD, 9);
        assertEquals(2, emprunt.joursRetard());
        assertEquals(new BigDecimal("0.30"), emprunt.penalite());
    }

    @Test
    void refuseUnLivreInconnu() {
        IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
                () -> service.emprunter(Isbn.depuis("9780000000000"), 5));
        assertEquals("Livre inconnu : 9780000000000", erreur.getMessage());
    }

    @Test
    void refuseUneDureeNegative() {
        assertThrows(IllegalArgumentException.class, () -> service.emprunter(ISBN_ROMAN, -1));
    }

    @Test
    void conserveLHistoriqueSansLeModifier() {
        service.emprunter(ISBN_ROMAN, 1);
        service.emprunter(ISBN_BD, 1);
        assertEquals(2, service.emprunts().size());
        assertThrows(UnsupportedOperationException.class, () -> service.emprunts().clear());
    }
}
