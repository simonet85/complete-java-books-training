package fr.exemple.bibliotheque.domaine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CatalogueTest {

    private static final Isbn ISBN_ROMAN = Isbn.depuis("9782070413119");
    private static final Isbn ISBN_BD = Isbn.depuis("9782800123456");

    private final Catalogue catalogue = new Catalogue();

    @Test
    void trouveUnLivreAjoute() {
        Livre livre = new Livre(ISBN_ROMAN, "Le Petit Prince", Categorie.ROMAN);
        catalogue.ajouter(livre);
        assertEquals(livre, catalogue.trouver(ISBN_ROMAN).orElseThrow());
    }

    @Test
    void retourneVidePourUnIsbnInconnu() {
        assertTrue(catalogue.trouver(ISBN_ROMAN).isEmpty());
    }

    @Test
    void refuseUnDoublon() {
        catalogue.ajouter(new Livre(ISBN_ROMAN, "Premier", Categorie.ROMAN));
        assertThrows(IllegalArgumentException.class,
                () -> catalogue.ajouter(new Livre(ISBN_ROMAN, "Second", Categorie.ROMAN)));
        assertEquals(1, catalogue.taille());
    }

    @Test
    void filtreParCategorie() {
        catalogue.ajouter(new Livre(ISBN_ROMAN, "Le Petit Prince", Categorie.ROMAN));
        catalogue.ajouter(new Livre(ISBN_BD, "Largo Winch", Categorie.BD));
        assertEquals(1, catalogue.parCategorie(Categorie.ROMAN).size());
        assertEquals("Largo Winch", catalogue.parCategorie(Categorie.BD).get(0).titre());
        assertEquals(2, catalogue.taille());
    }

    @Test
    void exposeUneListeNonModifiable() {
        catalogue.ajouter(new Livre(ISBN_ROMAN, "Le Petit Prince", Categorie.ROMAN));
        assertThrows(UnsupportedOperationException.class,
                () -> catalogue.tous().clear());
    }
}
