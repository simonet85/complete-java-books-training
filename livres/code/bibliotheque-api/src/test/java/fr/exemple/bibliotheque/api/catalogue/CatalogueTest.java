package fr.exemple.bibliotheque.api.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CatalogueTest {

    private final Catalogue catalogue = new Catalogue();

    @Test
    void contientSoixanteLivresDeterministes() {
        assertEquals(60, catalogue.tous().size());
        assertEquals("978-2-0000-0001-3", catalogue.tous().get(0).isbn());
        assertEquals(60, catalogue.tous().stream().map(Livre::isbn).distinct().count());
    }

    @Test
    void rechercheSansAccentEtSansCasse() {
        assertEquals(5, catalogue.rechercher("memoire", "").size());
        assertEquals(5, catalogue.rechercher("MÉMOIRE", "").size());
        assertEquals(1, catalogue.rechercher("memoire", "roman").size());
    }

    @Test
    void pagineSansDepasserLeTotal() {
        Catalogue.PageLivre page = catalogue.page("", "", 5, 7);
        assertEquals(7, page.contenu().size());
        assertEquals(60, page.total());
        assertEquals(9, page.pages());
        assertEquals(4, catalogue.page("", "", 8, 7).contenu().size());
    }

    @Test
    void refuseUnIsbnDejaPresent() {
        Livre livre = catalogue.tous().get(0);
        assertThrows(LivreDejaPresentException.class, () -> catalogue.ajouter(livre));
    }

    @Test
    void ajouteUnLivreEtLeRetrouve() {
        Livre livre = new Livre("978-2-9999-0001-7", "Nouveau", "Test", 2026, "essai", true);
        catalogue.ajouter(livre);

        assertTrue(catalogue.parIsbn("978-2-9999-0001-7").isPresent());
        assertEquals(61, catalogue.tous().size());
    }
}
