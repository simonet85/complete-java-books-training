package fr.exemple.bibliotheque.reservations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.exemple.bibliotheque.catalogue.Livre;
import fr.exemple.bibliotheque.membres.Membre;
import fr.exemple.bibliotheque.membres.Personne;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Le scénario du diagramme de séquence de la réservation (chapitre 8). */
class ServiceReservationTest {

    private static final LocalDate J0 = LocalDate.of(2026, 12, 1);

    private final ServiceReservation service = new ServiceReservation();
    private final Livre germinal = new Livre("9782253004226", "Germinal", "Émile Zola", 1885);
    private final Membre awa = new Membre("C-001", new Personne("Awa Koné", "awa@exemple.fr"), J0);
    private final Membre koffi = new Membre("C-002", new Personne("Koffi Yao", "koffi@exemple.fr"), J0);

    @Test
    void premierArrivePremierServi() {
        Reservation r1 = service.reserver(awa, germinal, J0);
        Reservation r2 = service.reserver(koffi, germinal, J0.plusDays(1));

        service.exemplaireRendu(germinal, J0.plusDays(5));
        assertEquals(EtatReservation.DISPONIBLE, r1.etat());
        assertEquals(EtatReservation.EN_ATTENTE, r2.etat());

        service.exemplaireRendu(germinal, J0.plusDays(6));
        assertEquals(EtatReservation.DISPONIBLE, r2.etat());
    }

    @Test
    void personneNAttendCeLivre() {
        assertTrue(service.exemplaireRendu(germinal, J0).isEmpty());
    }

    @Test
    void pasDeuxReservationsEnAttentePourLeMemeLivre() {
        service.reserver(awa, germinal, J0);
        assertThrows(IllegalStateException.class, () -> service.reserver(awa, germinal, J0));
    }
}
