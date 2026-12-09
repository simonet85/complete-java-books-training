package fr.exemple.bibliotheque;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CatalogueTest {

    private final Catalogue catalogue = Catalogue.creer(2_000);

    @Test
    void lesDeuxRecherchesDonnentLeMemeTotal() {
        Recherche lente = catalogue.rechercherLent("memoire");
        Recherche indexee = catalogue.rechercherIndexe("memoire");
        assertEquals(lente.total(), indexee.total());
        assertEquals(20, indexee.resultats().size());
        assertEquals(lente.resultats().get(0).isbn(), indexee.resultats().get(0).isbn());
    }

    @Test
    void laRechercheIgnoreLesAccentsEtLaCasse() {
        assertEquals(catalogue.rechercherLent("MÉMOIRE").total(),
                catalogue.rechercherIndexe("memoire").total());
    }

    @Test
    void lesDeuxCherchesParIsbnTrouventLeMemeLivre() {
        String isbn = Catalogue.isbn(1_234);
        assertNotNull(catalogue.trouverLent(isbn));
        assertEquals(catalogue.trouverLent(isbn), catalogue.trouverRapide(isbn));
    }

    @Test
    void unIsbnAbsentResteAbsent() {
        assertNull(catalogue.trouverLent(Catalogue.isbn(99_999)));
        assertNull(catalogue.trouverRapide(Catalogue.isbn(99_999)));
    }

    @Test
    void leJeuDeDonneesEstDeterministe() {
        Catalogue autre = Catalogue.creer(2_000);
        List<Livre> premiers = catalogue.livres().subList(0, 10);
        List<Livre> seconds = autre.livres().subList(0, 10);
        assertEquals(premiers, seconds);
    }
}
