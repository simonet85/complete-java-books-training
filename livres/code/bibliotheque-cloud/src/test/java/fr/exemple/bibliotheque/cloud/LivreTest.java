package fr.exemple.bibliotheque.cloud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LivreTest {

    @Test
    void jsonVaEtVient() throws Exception {
        Livre livre = new Livre("9780000000042", "La mer au bout de la nuit",
                "Adrien Malet", "Fantasy", 2018);
        String json = Json.ecrire(livre);
        Livre relu = Json.MAPPER.readValue(json, Livre.class);
        assertEquals(livre, relu);
    }

    @Test
    void cleObjetSuitLIsbn() {
        Livre livre = new Livre("9780000000042", "La mer", "A", "Roman", 2018);
        assertEquals("livres/9780000000042.json", livre.cleObjet());
    }

    @Test
    void isbnEtAnneeValides() {
        assertThrows(IllegalArgumentException.class,
                () -> new Livre("42", "La mer", "A", "Roman", 2018));
        assertThrows(IllegalArgumentException.class,
                () -> new Livre("9780000000042", "La mer", "A", "Roman", 1800));
    }
}
