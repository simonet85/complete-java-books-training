package fr.exemple.consommateur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.application.Bilan;
import fr.exemple.bibliotheque.application.ServiceEmprunt;
import fr.exemple.bibliotheque.domaine.Catalogue;
import fr.exemple.bibliotheque.domaine.Categorie;
import fr.exemple.bibliotheque.domaine.Isbn;
import fr.exemple.bibliotheque.domaine.Livre;
import fr.exemple.bibliotheque.regles.ReglesPret;
import org.junit.jupiter.api.Test;

class ConsommationGradleTest {

    @Test
    void consommeLaPlateformePublieeParGradle() {
        Catalogue catalogue = new Catalogue();
        Isbn isbn = Isbn.depuis("9782800123456");
        catalogue.ajouter(new Livre(isbn, "Largo Winch", Categorie.BD));
        ServiceEmprunt service = new ServiceEmprunt(catalogue, new ReglesPret());
        service.emprunter(isbn, 9);

        assertEquals("1 emprunts, 1 en retard, 0.30 EUR de penalites",
                Bilan.de(service).resume());
    }
}
