package fr.exemple.bibliotheque.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.patterns.adaptateur.AdaptateurCatalogueLegacy;
import fr.exemple.bibliotheque.patterns.adaptateur.CatalogueLegacyException;
import fr.exemple.bibliotheque.patterns.adaptateur.ServiceCatalogueLegacy;
import org.junit.jupiter.api.Test;

class AdaptateurCatalogueTest {

    private ServiceCatalogueLegacy legacy() {
        ServiceCatalogueLegacy legacy = new ServiceCatalogueLegacy();
        legacy.enregistrer("9782070412153|Germinal|Émile Zola");
        legacy.enregistrer("9782253004229|Candide|Voltaire");
        return legacy;
    }

    @Test
    void convertitUneLigneLegacyEnLivre() {
        AdaptateurCatalogueLegacy adapte = new AdaptateurCatalogueLegacy(legacy());
        assertEquals("Germinal", adapte.parIsbn("9782070412153").orElseThrow().titre());
        assertEquals("Émile Zola", adapte.parIsbn("9782070412153").orElseThrow().auteur());
    }

    @Test
    void traduitLExceptionLegacyEnAbsence() {
        AdaptateurCatalogueLegacy adapte = new AdaptateurCatalogueLegacy(legacy());
        assertTrue(adapte.parIsbn("0000000000000").isEmpty());
    }

    @Test
    void ignoreUneLigneCorrompueSansPerdreLesAutres() {
        ServiceCatalogueLegacy legacy = legacy();
        legacy.enregistrer("ligne corrompue");
        AdaptateurCatalogueLegacy adapte = new AdaptateurCatalogueLegacy(legacy);
        assertEquals(2, adapte.tous().size());
        assertFalse(adapte.tous().isEmpty());
    }

    @Test
    void laisseLAncienServiceLeverSaPropreException() {
        ServiceCatalogueLegacy legacy = legacy();
        assertThrows(CatalogueLegacyException.class, () -> legacy.chercher("0000000000000"));
    }
}
