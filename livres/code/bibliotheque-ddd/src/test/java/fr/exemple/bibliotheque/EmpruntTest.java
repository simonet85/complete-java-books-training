package fr.exemple.bibliotheque;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;
import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntOuvert;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntRendu;
import fr.exemple.bibliotheque.domaine.emprunt.Periode;
import fr.exemple.bibliotheque.domaine.livre.Isbn;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmpruntTest {

    private static final LocalDate DEBUT = LocalDate.of(2026, 12, 7);
    private static final Periode PERIODE = Periode.de(DEBUT, 21);

    private static Emprunt nouvelEmprunt() {
        return Emprunt.ouvrir(EmpruntId.de(1), new Isbn("978-2-1234-5678-9"),
                AdherentId.de("A-001"), 2, PERIODE);
    }

    @Test
    void ouvrirProduitUnEvenementEtUnePeriode() {
        Emprunt emprunt = nouvelEmprunt();
        assertEquals(1, emprunt.evenements().size());
        assertInstanceOf(EmpruntOuvert.class, emprunt.evenements().get(0));
        assertEquals(DEBUT, emprunt.evenements().get(0).date());
        assertTrue(emprunt.enCours());
        assertNull(emprunt.retour());
    }

    @Test
    void rendreProduitUnEvenementAvecLeRetard() {
        Emprunt rendu = nouvelEmprunt().rendre(LocalDate.of(2026, 12, 29));
        assertFalse(rendu.enCours());
        assertEquals(LocalDate.of(2026, 12, 29), rendu.retour());
        EmpruntRendu evenement = assertInstanceOf(EmpruntRendu.class, rendu.evenements().get(0));
        assertEquals(1, evenement.joursRetard());
        assertTrue(evenement.resume().contains("1 jour"));
    }

    @Test
    void unEmpruntNeSeRendQuUneFois() {
        Emprunt rendu = nouvelEmprunt().rendre(LocalDate.of(2026, 12, 29));
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> rendu.rendre(LocalDate.of(2026, 12, 30)));
        assertEquals("DEJA_RENDU", e.code());
    }

    @Test
    void leRetardEstNulAvantLaFinPrevue() {
        assertEquals(0, nouvelEmprunt().joursDeRetard(LocalDate.of(2026, 12, 20)));
        assertEquals(3, nouvelEmprunt().joursDeRetard(LocalDate.of(2026, 12, 31)));
    }

    @Test
    void reconstituerNeRejouePasDEvenement() {
        Emprunt emprunt = Emprunt.reconstituer(EmpruntId.de(7), new Isbn("978-2-1234-5678-9"),
                AdherentId.de("A-001"), 1, PERIODE, LocalDate.of(2026, 12, 29));
        assertTrue(emprunt.evenements().isEmpty());
        assertEquals(1, emprunt.joursDeRetard(LocalDate.of(2027, 1, 1)));
    }
}
