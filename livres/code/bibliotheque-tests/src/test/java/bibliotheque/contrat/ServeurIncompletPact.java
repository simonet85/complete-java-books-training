package bibliotheque.contrat;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

/** Un fournisseur volontairement incomplet : il omet le champ auteur. */
@Provider("bibliotheque-api")
@PactFolder("pacts")
class ServeurIncompletPact {

    static HttpServer serveur;

    @BeforeAll
    static void demarrer() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/livres/", echange -> {
            String chemin = echange.getRequestURI().getPath();
            if ("/livres/111".equals(chemin)) {
                repondre(echange, 200,
                        "{\"isbn\":\"111\",\"titre\":\"Germinal\",\"disponible\":true}");
            } else {
                repondre(echange, 404, "{\"erreur\":\"absent\"}");
            }
        });
        serveur.start();
    }

    private static void repondre(com.sun.net.httpserver.HttpExchange echange, int statut, String corps)
            throws IOException {
        byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(statut, octets.length);
        try (OutputStream sortie = echange.getResponseBody()) {
            sortie.write(octets);
        }
    }

    @AfterAll
    static void arreter() {
        serveur.stop(0);
    }

    @BeforeEach
    void cible(PactVerificationContext contexte) {
        contexte.setTarget(new HttpTestTarget("127.0.0.1", serveur.getAddress().getPort()));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifierLeContrat(PactVerificationContext contexte) {
        contexte.verifyInteraction();
    }

    @State("le catalogue contient Germinal")
    void germinalExiste() {
    }

    @State("le catalogue ne contient pas l'ISBN 999")
    void isbn999Absent() {
    }
}
