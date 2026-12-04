package fr.exemple.bibliotheque.emprunts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.membres.Personne;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Vérifie chaque transition du diagramme d'états de l'emprunt (chapitre 5). */
class EmpruntTest {

    private static final LocalDate J0 = LocalDate.of(2026, 12, 1);

    private final Membre awa = new Membre("C-001", new Personne("Awa Koné", "awa@exemple.fr"), J0);
    private final Livre germinal = new Livre("9782253004226", "Germinal", "Émile Zola", 1885);
    private final Emprunt emprunt = new Emprunt(germinal.ajouterExemplaire("GER-001"), awa, J0, 21);

    @Test
    void enCoursPuisEnRetardAvecLeTemps() {
        assertEquals(EtatEmprunt.EN_COURS, emprunt.etat(J0.plusDays(21)));   // dernier jour : encore à l'heure
        assertEquals(EtatEmprunt.EN_RETARD, emprunt.etat(J0.plusDays(22)));
        assertEquals(1, emprunt.joursDeRetard(J0.plusDays(22)));
    }

    @Test
    void rendreDepuisEnCoursOuEnRetard() {
        emprunt.rendre(J0.plusDays(25));
        assertEquals(EtatEmprunt.RENDU, emprunt.etat(J0.plusDays(40)));
        assertEquals(4, emprunt.joursDeRetard(J0.plusDays(40)));            // figé au jour du retour
    }

    @Test
    void onNeRendPasDeuxFois() {
        emprunt.rendre(J0.plusDays(3));
        assertThrows(IllegalStateException.class, () -> emprunt.rendre(J0.plusDays(4)));
    }

    @Test
    void prolongerSeulementEnCours() {
        emprunt.prolonger(7, J0.plusDays(10));
        assertEquals(J0.plusDays(28), emprunt.finPrevue());
        assertThrows(IllegalStateException.class, () -> emprunt.prolonger(7, J0.plusDays(30)));
    }
}
