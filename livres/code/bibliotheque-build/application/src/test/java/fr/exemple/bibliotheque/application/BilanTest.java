package fr.exemple.bibliotheque.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Categorie;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BilanTest {

    @Test
    void bilanVide() {
        Bilan bilan = new Bilan(List.of());
        assertEquals(0, bilan.nombreEmprunts());
        assertEquals(0, bilan.nombreEnRetard());
        assertEquals(new BigDecimal("0.00"), bilan.totalPenalites());
        assertTrue(bilan.plusRetardataire().isEmpty());
        assertEquals("0 emprunts, 0 en retard, 0.00 EUR de penalites", bilan.resume());
    }

    @Test
    void agregeLesEmprunts() {
        Catalogue catalogue = new Catalogue();
        Isbn roman = Isbn.depuis("9782070413119");
        Isbn bd = Isbn.depuis("9782800123456");
        catalogue.ajouter(new Livre(roman, "Le Petit Prince", Categorie.ROMAN));
        catalogue.ajouter(new Livre(bd, "Largo Winch", Categorie.BD));
        ServiceEmprunt service = new ServiceEmprunt(catalogue, new ReglesPret());
        service.emprunter(roman, 26);
        service.emprunter(bd, 7);

        Bilan bilan = Bilan.de(service);

        assertEquals(2, bilan.nombreEmprunts());
        assertEquals(1, bilan.nombreEnRetard());
        assertEquals(new BigDecimal("0.75"), bilan.totalPenalites());
        assertEquals("Le Petit Prince", bilan.plusRetardataire().orElseThrow().livre().titre());
    }

    @Test
    void resumeLisible() {
        Catalogue catalogue = new Catalogue();
        Isbn bd = Isbn.depuis("9782800123456");
        catalogue.ajouter(new Livre(bd, "Largo Winch", Categorie.BD));
        ServiceEmprunt service = new ServiceEmprunt(catalogue, new ReglesPret());
        service.emprunter(bd, 15);

        assertEquals("1 emprunts, 1 en retard, 1.20 EUR de penalites",
                Bilan.de(service).resume());
    }
}
