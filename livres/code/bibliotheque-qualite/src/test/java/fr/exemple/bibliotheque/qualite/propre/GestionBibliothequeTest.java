package fr.exemple.bibliotheque.qualite.propre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class GestionBibliothequeTest {

    private static final Isbn ISBN = Isbn.depuis("9782070413119");
    private static final Livre LIVRE =
            new Livre(ISBN, "Moby Dick", "Herman Melville", 1851, Categorie.ROMAN);

    @Test
    void ajouteEtPreteUnLivre() {
        GestionBibliotheque gestion = new GestionBibliotheque();
        gestion.ajouter(LIVRE);
        Emprunt emprunt = gestion.emprunter(ISBN, "ada", LocalDate.of(2026, 12, 7));
        assertEquals(LocalDate.of(2026, 12, 28), emprunt.echeance());
        assertEquals(1, gestion.taille());
        assertTrue(gestion.trouver(ISBN).isPresent());
    }

    @Test
    void refuseUnPretSurUnLivreAbsent() {
        GestionBibliotheque gestion = new GestionBibliotheque();
        LocalDate debut = LocalDate.of(2026, 12, 7);
        assertThrows(IllegalArgumentException.class,
                () -> gestion.emprunter(ISBN, "ada", debut));
        assertFalse(gestion.trouver(ISBN).isPresent());
    }

    @Test
    void produitUnRapportLisible() {
        GestionBibliotheque gestion = new GestionBibliotheque();
        gestion.ajouter(LIVRE);
        String rapport = gestion.rapport();
        assertTrue(rapport.startsWith("Catalogue (1 livres)"));
        assertTrue(rapport.contains("- Moby Dick (1851)"));
    }
}
