package fr.exemple.bibliotheque.qualite.avant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestionBibliothequeAvantTest {

    private static final String ISBN = "9782070413119";
    private final GestionBibliothequeAvant gestion = new GestionBibliothequeAvant();

    @BeforeEach
    void videLeCatalogue() {
        GestionBibliothequeAvant.catalogue.clear();
    }

    @Test
    void ajouteUnLivreSurLeCheminNominal() {
        gestion.ajouter(ISBN, "Moby Dick", "Herman Melville", 1851, "roman");
        assertEquals(1, GestionBibliothequeAvant.catalogue.size());
        assertTrue(gestion.resume().contains("Moby Dick (1851)"));
    }

    @Test
    void refuseUnIsbnTropCourt() {
        assertThrows(IllegalArgumentException.class,
                () -> gestion.ajouter("978", "Moby Dick", "Herman Melville", 1851, "roman"));
    }

    @Test
    void appliqueLesDureesHistoriques() {
        assertEquals(21, gestion.dureePret("roman"));
        assertEquals(14, gestion.dureePret("essai"));
        assertEquals(7, gestion.dureePret("bd"));
        assertEquals(0, gestion.dureePret("inconnue"));
    }

    @Test
    void calculeEtPlafonneLAmende() {
        assertEquals(0.0, gestion.amende(0), 0.0001);
        assertEquals(1.5, gestion.amende(10), 0.0001);
        assertEquals(15.0, gestion.amende(200), 0.0001);
    }

    @Test
    void rendNullPourUnLivreAbsent() {
        assertNull(gestion.emprunter(ISBN, "ada", 0));
    }
}
