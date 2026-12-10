package fr.exemple.bibliotheque.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.application.Bilan;
import fr.exemple.bibliotheque.application.Emprunt;
import fr.exemple.bibliotheque.application.ServiceEmprunt;
import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Categorie;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ParcoursIT {

    private final Isbn roman = Isbn.depuis("9782070413119");
    private final Isbn bd = Isbn.depuis("9782800123456");
    private final ServiceEmprunt service;

    ParcoursIT() {
        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Livre(roman, "Le Petit Prince", Categorie.ROMAN));
        catalogue.ajouter(new Livre(bd, "Largo Winch", Categorie.BD));
        service = new ServiceEmprunt(catalogue, new ReglesPret());
    }

    @Test
    void parcoursCompletCatalogueVersBilan() {
        Emprunt premier = service.emprunter(roman, 30);
        service.emprunter(bd, 7);

        assertEquals(9, premier.joursRetard());
        assertEquals("2 emprunts, 1 en retard, 1.35 EUR de penalites",
                Bilan.de(service).resume());
    }

    @Test
    void penalitePlafonneeEnBoutDeChaine() {
        Emprunt emprunt = service.emprunter(bd, 500);
        assertEquals(ReglesPret.PLAFOND, emprunt.penalite());
        assertEquals(new BigDecimal("15.00"), Bilan.de(service).totalPenalites());
    }
}
