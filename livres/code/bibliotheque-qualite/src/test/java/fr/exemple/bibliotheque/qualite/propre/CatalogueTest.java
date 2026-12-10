package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CatalogueTest {

    private static final Isbn ISBN = Isbn.depuis("9782070413119");

    @Test
    void ajouteEtRetrouveUnLivre() {
        Catalogue catalogue = new Catalogue();
        Livre livre = new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN);
        catalogue.ajouter(livre);
        assertEquals(1, catalogue.taille());
        assertTrue(catalogue.contient(ISBN));
        assertEquals(livre, catalogue.trouver(ISBN).orElseThrow());
    }

    @Test
    void refuseUnDoublon() {
        Catalogue catalogue = new Catalogue();
        Livre livre = new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN);
        catalogue.ajouter(livre);
        assertThrows(IllegalArgumentException.class, () -> catalogue.ajouter(livre));
    }

    @Test
    void exposeUneListeNonModifiable() {
        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN));
        List<Livre> livres = catalogue.tous();
        assertThrows(UnsupportedOperationException.class, livres::clear);
    }

    @Test
    void absentSiIsbnInconnu() {
        Catalogue catalogue = new Catalogue();
        assertFalse(catalogue.contient(Isbn.depuis("9782253004226")));
        assertTrue(catalogue.trouver(Isbn.depuis("9782253004226")).isEmpty());
    }
}
