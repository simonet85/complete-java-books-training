package fr.exemple.bibliotheque.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LivreTest {

    @Test
    void unExemplaireConnaitSonLivre() {
        Livre germinal = new Livre("9782253004226", "Germinal", "Émile Zola", 1885);
        Exemplaire ex = germinal.ajouterExemplaire("GER-001");
        germinal.ajouterExemplaire("GER-002");

        assertSame(germinal, ex.livre());               // navigation Exemplaire -> Livre
        assertEquals(2, germinal.exemplaires().size()); // navigation Livre -> Exemplaire (0..*)
    }

    @Test
    void laListeDesExemplairesNeSeModifiePasDeLExterieur() {
        Livre germinal = new Livre("9782253004226", "Germinal", "Émile Zola", 1885);
        assertThrows(UnsupportedOperationException.class,
                () -> germinal.exemplaires().add(null));
    }
}
