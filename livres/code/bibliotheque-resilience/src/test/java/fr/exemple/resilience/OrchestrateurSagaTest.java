package fr.exemple.resilience;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrchestrateurSagaTest {

    private static Adherents adherentsSimules() {
        return id -> {
            if ("PANNE".equals(id)) {
                throw new Adherents.IndisponibleException("notification indisponible");
            }
            if (id.startsWith("X-")) {
                throw new Adherents.IntrouvableException(id);
            }
            return new Adherents.Adherent(id, "Adherent " + id, true);
        };
    }

    @Test
    void uneSagaReussieConfirmeReservationEtEmprunt() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            OrchestrateurSaga saga = new OrchestrateurSaga(base,
                    new ServiceEmprunts(base), adherentsSimules());

            OrchestrateurSaga.Resultat resultat = saga.derouler("978-1", "A-001", "A-001");

            assertTrue(resultat.reussie());
            assertNull(resultat.motif());
            assertEquals("CONFIRMEE", base.statutReservation(resultat.reservationId()));
            assertEquals("ACTIF", base.statutEmprunt(resultat.empruntId()));
            assertTrue(resultat.journal().get(resultat.journal().size() - 1).contains("CONFIRMEE"));
        }
    }

    @Test
    void unAdherentInconnuAnnuleLaReservationSansEmprunt() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            OrchestrateurSaga saga = new OrchestrateurSaga(base,
                    new ServiceEmprunts(base), adherentsSimules());

            OrchestrateurSaga.Resultat resultat = saga.derouler("978-1", "X-404", "A-001");

            assertFalse(resultat.reussie());
            assertNull(resultat.empruntId());
            assertEquals("ANNULEE", base.statutReservation(resultat.reservationId()));
            assertEquals(0, base.compter("emprunt"));
        }
    }

    @Test
    void uneNotificationQuiEchoueAnnuleEmpruntEtReservation() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            OrchestrateurSaga saga = new OrchestrateurSaga(base,
                    new ServiceEmprunts(base), adherentsSimules());

            OrchestrateurSaga.Resultat resultat = saga.derouler("978-1", "A-001", "PANNE");

            assertFalse(resultat.reussie());
            assertNotNull(resultat.empruntId());
            assertEquals("ANNULE", base.statutEmprunt(resultat.empruntId()));
            assertEquals("ANNULEE", base.statutReservation(resultat.reservationId()));
            assertTrue(resultat.journal().stream().anyMatch(l -> l.contains("compensation emprunt")));
            assertTrue(resultat.journal().stream().anyMatch(l -> l.contains("compensation réservation")));
        }
    }

    @Test
    void chaqueEssaiRateCreeSaPropreReservationCompensee() throws Exception {
        try (BaseDonnees base = BaseDonnees.memoire()) {
            OrchestrateurSaga saga = new OrchestrateurSaga(base,
                    new ServiceEmprunts(base), adherentsSimules());

            OrchestrateurSaga.Resultat premier = saga.derouler("978-1", "A-001", "PANNE");
            OrchestrateurSaga.Resultat second = saga.derouler("978-2", "A-001", "PANNE");

            assertEquals(2, base.compter("reservation"));
            assertEquals("ANNULEE", base.statutReservation(premier.reservationId()));
            assertEquals("ANNULEE", base.statutReservation(second.reservationId()));
        }
    }
}
