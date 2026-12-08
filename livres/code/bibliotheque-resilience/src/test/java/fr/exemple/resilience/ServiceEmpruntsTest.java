package fr.exemple.resilience;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceEmpruntsTest {

    @Test
    void laMemeCleRenvoieLeMemeEmprunt() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            ServiceEmprunts.ResultatIdempotent premier = service.emprunterIdempotent("c-1", "978-1", "A-001");
            ServiceEmprunts.ResultatIdempotent second = service.emprunterIdempotent("c-1", "978-2", "A-002");

            assertTrue(premier.nouveau());
            assertFalse(second.nouveau());
            assertEquals(premier.emprunt().id(), second.emprunt().id());
            assertEquals("978-1", second.emprunt().isbn());
            assertEquals(1, base.compter("emprunt"));
        }
    }

    @Test
    void deuxClesDifferentesCreentDeuxEmprunts() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            assertTrue(service.emprunterIdempotent("c-1", "978-1", "A-001").nouveau());
            assertTrue(service.emprunterIdempotent("c-2", "978-1", "A-001").nouveau());
            assertEquals(2, base.compter("emprunt"));
        }
    }

    @Test
    void lOutboxNaissanceAvecLEmprunt() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox("978-1", "A-001");
            assertEquals(1, base.outboxNonPublies(10).size());
            assertEquals("EMPRUNT_CREE", base.outboxNonPublies(10).get(0).type());
        }
    }

    @Test
    void lempruntDeSagaEstActif() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            long id = new ServiceEmprunts(base).emprunterPourSaga("978-1", "A-001");
            assertEquals("ACTIF", base.statutEmprunt(id));
        }
    }
}
