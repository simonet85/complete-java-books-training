package fr.exemple.resilience;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseDonneesTest {

    @Test
    void empruntEtEvenementSontEcritsDansLaMemeTransaction() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            long id = service.emprunterAvecOutbox("978-1", "A-001");

            assertEquals(1, base.compter("emprunt"));
            assertEquals(1, base.compter("outbox"));
            BaseDonnees.EvenementOutbox evenement = base.outboxNonPublies(10).get(0);
            assertEquals(Evenements.EMPRUNT_CREE, evenement.type());
            assertTrue(evenement.payload().contains("\"empruntId\":" + id));
        }
    }

    @Test
    void unEchecDuPayloadAnnuleLesDeuxEcritures() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            assertThrows(IllegalStateException.class, () -> base.creerEmpruntAvecEvenement(
                    "978-1", "A-001", Evenements.EMPRUNT_CREE,
                    id -> {
                        throw new IllegalStateException("panne de serialisation");
                    },
                    "evt-1"));

            assertEquals(0, base.compter("emprunt"));
            assertEquals(0, base.compter("outbox"));
        }
    }

    @Test
    void uneLignePublieeSortDuLot() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            service.emprunterAvecOutbox("978-1", "A-001");
            service.emprunterAvecOutbox("978-2", "A-002");

            long premier = base.outboxNonPublies(10).get(0).id();
            base.marquerPublie(premier);

            assertEquals(1, base.outboxNonPublies(10).size());
        }
    }

    @Test
    void lesEvenementsConsommesSontMemorises() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            assertEquals(false, base.dejaConsomme("evt-1"));
            base.marquerConsomme("evt-1");
            assertTrue(base.dejaConsomme("evt-1"));
            assertEquals(1, base.compter("consommation"));
        }
    }

    @Test
    void leStatutDUnEmpruntPeutEtreAnnule() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            ServiceEmprunts service = new ServiceEmprunts(base);
            long id = service.emprunterPourSaga("978-1", "A-001");
            assertEquals("ACTIF", base.statutEmprunt(id));
            base.annulerEmprunt(id);
            assertEquals("ANNULE", base.statutEmprunt(id));
        }
    }
}
