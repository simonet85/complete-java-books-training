package fr.exemple.bibliotheque.reservations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.membres.Personne;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Une méthode de test par chemin du diagramme d'états de la réservation (chapitre 8). */
class ReservationTest {

    private static final LocalDate J0 = LocalDate.of(2026, 12, 1);

    private final Membre awa = new Membre("C-001", new Personne("Awa Koné", "awa@exemple.fr"), J0);
    private final Reservation r =
            new Reservation(awa, new Livre("9782253004226", "Germinal", "Émile Zola", 1885), J0);

    @Test
    void cheminNormal() {
        assertEquals(EtatReservation.EN_ATTENTE, r.etat());
        r.signalerDisponible(J0.plusDays(10));
        assertEquals(J0.plusDays(17), r.limiteRetrait());
        r.honorer(J0.plusDays(12));
        assertEquals(EtatReservation.HONOREE, r.etat());
    }

    @Test
    void expireSiLeMembreVientTropTard() {
        r.signalerDisponible(J0);
        assertThrows(IllegalStateException.class, () -> r.honorer(J0.plusDays(8)));
        assertEquals(EtatReservation.EXPIREE, r.etat());
    }

    @Test
    void annulerEnAttenteOuDisponible() {
        r.annuler();
        assertEquals(EtatReservation.ANNULEE, r.etat());
    }

    @Test
    void transitionsInterdites() {
        assertThrows(IllegalStateException.class, () -> r.honorer(J0));       // pas encore disponible
        r.signalerDisponible(J0);
        r.honorer(J0.plusDays(1));
        assertThrows(IllegalStateException.class, r::annuler);                 // déjà honorée
        assertThrows(IllegalStateException.class, () -> r.signalerDisponible(J0));
    }
}
