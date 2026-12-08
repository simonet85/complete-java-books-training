package fr.exemple.resilience;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutboxTest {

    @Test
    void lEditeurPubliePuisMarque() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox("978-1", "A-001");
            service.emprunterAvecOutbox("978-2", "A-002");

            EditeurOutbox.Bilan bilan = new EditeurOutbox(base, bus).publierLot(10);

            assertEquals(2, bilan.publies());
            assertEquals(0, bilan.restants());
            assertEquals(2, bus.publies().size());
            assertEquals(0, base.outboxNonPublies(10).size());
        }
    }

    @Test
    void unLotEstBorne() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            for (int i = 0; i < 5; i++) {
                service.emprunterAvecOutbox("978-" + i, "A-001");
            }
            EditeurOutbox.Bilan bilan = new EditeurOutbox(base, bus).publierLot(2);
            assertEquals(2, bilan.publies());
            assertEquals(3, bilan.restants());
        }
    }

    @Test
    void lEvenementPubliePorteSonIdentifiant() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            new ServiceEmprunts(base).emprunterAvecOutbox("978-1", "A-001");
            new EditeurOutbox(base, bus).publierLot(10);

            BusEvenements.Evenement evenement = bus.publies().get(0);
            assertFalse(evenement.evenementId().isBlank());
            assertEquals(Evenements.EMPRUNT_CREE, evenement.type());
            assertTrue(evenement.payload().contains("978-1"));
        }
    }

    @Test
    void leConsommateurTraitePuisIgnoreLeDoublon() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire();
             BusEnMemoire bus = new BusEnMemoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox("978-1", "A-001");
            service.emprunterAvecOutbox("978-2", "A-002");
            new EditeurOutbox(base, bus).publierLot(10);

            ConsommateurIdempotent consommateur = new ConsommateurIdempotent(base);
            List<BusEvenements.Evenement> lot = bus.publies();

            ConsommateurIdempotent.Bilan premier = consommateur.traiter(lot);
            ConsommateurIdempotent.Bilan rejeu = consommateur.traiter(lot);

            assertEquals(2, premier.traites());
            assertEquals(0, premier.ignores());
            assertEquals(0, rejeu.traites());
            assertEquals(2, rejeu.ignores());
            assertEquals(2, base.compter("consommation"));
        }
    }

    @Test
    void recevoirAttendLeLotSansBloquerIndefiniment() throws Exception {
        try (BusEnMemoire bus = new BusEnMemoire()) {
            bus.publier(new BusEvenements.Evenement("e-1", "T", "{}"));
            assertEquals(1, bus.recevoir(10, Duration.ofMillis(50)).size());
            assertEquals(0, bus.recevoir(10, Duration.ofMillis(50)).size());
        }
    }
}
