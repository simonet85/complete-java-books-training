package fr.exemple.bibliotheque;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.catalogue.Livre;
import org.junit.jupiter.api.Test;

class AtelierTest extends BaseDeTest {

    @Test
    void trouverUnLivreParSaCle() {
        Livre livre = emf().callInTransaction(em -> em.find(Livre.class, 2L));

        assertEquals("Germinal", livre.titre());
        assertEquals("Émile Zola", livre.auteur());
        JournalSql.enregistrer("ch00-find");
    }
}
