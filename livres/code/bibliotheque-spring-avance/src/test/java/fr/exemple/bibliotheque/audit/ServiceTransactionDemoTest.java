package fr.exemple.bibliotheque.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@SpringBootTest
@ActiveProfiles("test")
class ServiceTransactionDemoTest {

    @Autowired
    private ServiceTransactionDemo demo;
    @Autowired
    private JournalAuditRepository journal;

    @Test
    void uneNouvelleTransactionSurvitAuRollback() {
        long avant = journal.countByType("DEMO_REQUIRES_NEW");

        assertThrows(RegleMetierException.class, () -> demo.nouvelleTransactionSurvit());

        assertEquals(avant + 1, journal.countByType("DEMO_REQUIRES_NEW"));
    }

    @Test
    void laTransactionCouranteDisparait() {
        long avant = journal.countByType("DEMO_REQUIRED");

        assertThrows(RegleMetierException.class, () -> demo.transactionCouranteDisparait());

        assertEquals(avant, journal.countByType("DEMO_REQUIRED"));
    }

    @Test
    void lautoInvocationIgnoreLeProxy() {
        long avant = journal.countByType("DEMO_AUTO_INVOCATION");

        assertThrows(RegleMetierException.class, () -> demo.autoInvocationIgnoreLeProxy());

        assertEquals(avant, journal.countByType("DEMO_AUTO_INVOCATION"));
    }
}
