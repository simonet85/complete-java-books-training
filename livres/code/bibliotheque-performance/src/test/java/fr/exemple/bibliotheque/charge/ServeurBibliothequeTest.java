package fr.exemple.bibliotheque.charge;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServeurBibliothequeTest {

    @Test
    void leServeurSertLesDeuxModesEtLaSante() throws Exception {
        try (ServeurBibliotheque.Serveur serveur = ServeurBibliotheque.demarrer(0, 1_000)) {
            HttpClient client = HttpClient.newHttpClient();
            String base = "http://127.0.0.1:" + serveur.port();

            HttpResponse<String> sante = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/sante")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, sante.statusCode());
            assertTrue(sante.body().contains("UP"));

            HttpResponse<String> lent = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/recherche?mode=lent&q=memoire")).build(),
                    HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> indexe = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/recherche?mode=indexe&q=memoire")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, lent.statusCode());
            assertEquals(200, indexe.statusCode());
            assertTrue(lent.body().contains("\"total\":50"));
            assertEquals(lent.body().replace("\"total\":50", ""),
                    indexe.body().replace("\"total\":50", ""));
        }
    }

    @Test
    void unModeInconnuEstRefuse() throws Exception {
        try (ServeurBibliotheque.Serveur serveur = ServeurBibliotheque.demarrer(0, 100)) {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> reponse = client.send(
                    HttpRequest.newBuilder(URI.create(
                            "http://127.0.0.1:" + serveur.port() + "/recherche?mode=magique")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(400, reponse.statusCode());
        }
    }
}
