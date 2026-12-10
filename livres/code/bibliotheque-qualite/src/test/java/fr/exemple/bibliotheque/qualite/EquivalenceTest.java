package fr.exemple.bibliotheque.qualite;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.exemple.bibliotheque.qualite.avant.GestionBibliothequeAvant;
import fr.exemple.bibliotheque.qualite.propre.Catalogue;
import fr.exemple.bibliotheque.qualite.propre.Categorie;
import fr.exemple.bibliotheque.qualite.propre.Isbn;
import fr.exemple.bibliotheque.qualite.propre.Livre;
import fr.exemple.bibliotheque.qualite.propre.RapportTexte;
import fr.exemple.bibliotheque.qualite.propre.ReglesPret;
import org.junit.jupiter.api.Test;

/** Le refactoring ne change pas le metier : durees, amendes et etiquettes. */
class EquivalenceTest {

    private static final String ISBN_ANCIEN = "9782070413119";
    private static final String ISBN_RECENT = "9782070368228";

    private final GestionBibliothequeAvant avant = new GestionBibliothequeAvant();
    private final ReglesPret propre = new ReglesPret();

    @Test
    void memesDureesParCategorie() {
        for (String code : new String[] {"roman", "essai", "bd"}) {
            assertEquals(avant.dureePret(code), Categorie.depuis(code).dureePretJours());
        }
    }

    @Test
    void memesAmendesPourTousLesRetards() {
        for (int jours : new int[] {-5, 0, 1, 7, 20, 100, 200}) {
            assertEquals(avant.amende(jours), propre.amende(jours), 0.0001);
        }
    }

    @Test
    void memesEtiquettesPourLesLivresRecents() {
        GestionBibliothequeAvant.catalogue.clear();
        avant.ajouter(ISBN_ANCIEN, "Moby Dick", "Herman Melville", 1851, "roman");
        avant.ajouter(ISBN_RECENT, "La Nausee", "Jean-Paul Sartre", 1938, "roman");
        Catalogue catalogue = new Catalogue();
        catalogue.ajouter(new Livre(Isbn.depuis(ISBN_ANCIEN), "Moby Dick",
                "Herman Melville", 1851, Categorie.ROMAN));
        catalogue.ajouter(new Livre(Isbn.depuis(ISBN_RECENT), "La Nausee",
                "Jean-Paul Sartre", 1938, Categorie.ROMAN));
        assertEquals(avant.etiquettes(), new RapportTexte().etiquettes(catalogue));
    }
}
