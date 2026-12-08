package fr.exemple.resilience;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceAdherentsTest {

    @Test
    void leReessaiAbsorbeDeuxPannes() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            assertEquals("Claire Dubois", service.chercher("A-004").nom());
            assertEquals(3, stub.appels("A-004"));
            assertEquals(1, service.reessai().getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt());
        }
    }

    @Test
    void leReessaiSabandonneApresTroisTentatives() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            assertThrows(Adherents.IndisponibleException.class, () -> service.chercher("A-002"));
            assertEquals(3, stub.appels("A-002"));
        }
    }

    @Test
    void leDisjoncteurSOuvreApresQuatreEchecs() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            for (int i = 0; i < 4; i++) {
                assertThrows(Adherents.IndisponibleException.class, () -> service.chercher("A-005"));
            }
            assertThrows(CallNotPermittedException.class, () -> service.chercher("A-005"));
            assertEquals("OPEN", service.disjoncteur().getState().name());
            assertEquals(12, stub.appels("A-005"));
        }
    }

    @Test
    void laCloisonRefuseAuDelaDeDeuxAppelsSimultanes() throws Exception {
        ExecutorService executeur = Executors.newFixedThreadPool(6);
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = new ServiceAdherents(new ClientAdherentsHttp(stub.port()),
                     PolitiquesResilience.cloison(2),
                     PolitiquesResilience.disjoncteur(),
                     PolitiquesResilience.reessai(1, Duration.ZERO),
                     PolitiquesResilience.delai(Duration.ofSeconds(5)))) {
            CountDownLatch depart = new CountDownLatch(1);
            List<Future<String>> taches = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                taches.add(executeur.submit(() -> {
                    depart.await();
                    try {
                        service.chercher("A-003");
                        return "accepte";
                    } catch (io.github.resilience4j.bulkhead.BulkheadFullException e) {
                        return "rejete";
                    }
                }));
            }
            depart.countDown();
            long acceptes = 0;
            for (Future<String> tache : taches) {
                if ("accepte".equals(tache.get(10, TimeUnit.SECONDS))) {
                    acceptes++;
                }
            }
            assertEquals(2, acceptes);
        } finally {
            executeur.shutdownNow();
        }
    }

    @Test
    void leDelaiInterromptUneReponseTropLente() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = new ServiceAdherents(new ClientAdherentsHttp(stub.port()),
                     PolitiquesResilience.cloison(2),
                     PolitiquesResilience.disjoncteur(),
                     PolitiquesResilience.reessai(1, Duration.ZERO),
                     PolitiquesResilience.delai(Duration.ofMillis(250)))) {
            assertThrows(TimeoutException.class, () -> service.chercher("A-003"));
            assertEquals(1, stub.appels("A-003"));
        }
    }

    @Test
    void uneExceptionMetierNEstPasReessayee() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0);
             ServiceAdherents service = ServiceAdherents.standard(new ClientAdherentsHttp(stub.port()))) {
            assertInstanceOf(Adherents.IntrouvableException.class,
                    assertThrows(Exception.class, () -> service.chercher("A-006")));
            assertEquals(1, stub.appels("A-006"));
        }
    }
}
