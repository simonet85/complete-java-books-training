package fr.exemple.resilience;

import org.junit.jupiter.api.Test;

import java.net.http.HttpTimeoutException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientAdherentsHttpTest {

    @Test
    void unAdherentConnuEstLu() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0)) {
            Adherents.Adherent a = new ClientAdherentsHttp(stub.port()).chercher("A-001");
            assertEquals("A-001", a.id());
            assertEquals("Alice Martin", a.nom());
        }
    }

    @Test
    void deuxPannesPuisSuccesPourA004() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0)) {
            ClientAdherentsHttp client = new ClientAdherentsHttp(stub.port());
            assertThrows(Adherents.IndisponibleException.class, () -> client.chercher("A-004"));
            assertThrows(Adherents.IndisponibleException.class, () -> client.chercher("A-004"));
            assertEquals("Claire Dubois", client.chercher("A-004").nom());
            assertEquals(3, stub.appels("A-004"));
        }
    }

    @Test
    void unAdherentInconnuEstIntrouvable() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0)) {
            assertThrows(Adherents.IntrouvableException.class,
                    () -> new ClientAdherentsHttp(stub.port()).chercher("A-006"));
        }
    }

    @Test
    void leDelaiDeReponseEstRespecte() throws Exception {
        try (StubAdherents stub = StubAdherents.demarrer(0)) {
            ClientAdherentsHttp client = new ClientAdherentsHttp(
                    "http://127.0.0.1:" + stub.port(), Duration.ofMillis(300), Duration.ofMillis(150));
            assertThrows(HttpTimeoutException.class, () -> client.chercher("A-003"));
        }
    }
}
